package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.BizException;
import com.wms.common.AuthContext;
import com.wms.common.Utils;
import com.wms.dto.OrderDtos.*;
import com.wms.entity.*;
import com.wms.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OutboundService {

    private final OutboundOrderMapper orderMapper;
    private final OutboundItemMapper itemMapper;
    private final WaveMapper waveMapper;
    private final InventoryMapper inventoryMapper;
    private final SkuMapper skuMapper;
    private final SettlementMapper settlementMapper;
    private final LocationMapper locationMapper;
    private final InventoryBatchMapper batchMapper;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final OperationLogService operationLogService;
    private final InventoryFlowService inventoryFlowService;

    /**
     * 已有客户名称，用于新建出库单时选择
     */
    public List<String> customers(Long warehouseId) {
        Long scope = AuthContext.scope(warehouseId);
        return orderMapper.selectCustomers(scope);
    }

    public IPage<Map<String, Object>> page(long page, long size, String kw, String status,
                                           Boolean overdue, Long warehouseId) {
        return orderMapper.selectOrderPage(new Page<>(page, size), kw, status, overdue,
                AuthContext.scope(warehouseId));
    }

    public Map<String, Object> detail(Long id) {
        OutboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("出库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权查看其他仓库的单据");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", order);
        result.put("items", orderMapper.selectItems(id));
        return result;
    }

    /**
     * 创建出库单：逐条锁定库存，任一条不足则整单回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public Long create(OutboundCreateReq req) {
        int totalQty = req.items().stream().mapToInt(OutboundItemReq::qty).sum();
        BigDecimal amount = BigDecimal.ZERO;
        for (OutboundItemReq item : req.items()) {
            Sku sku = skuMapper.selectById(item.skuId());
            if (sku == null) {
                throw new BizException("商品不存在：" + item.skuId());
            }
            BigDecimal price = sku.getPrice() == null ? BigDecimal.ZERO : sku.getPrice();
            amount = amount.add(price.multiply(BigDecimal.valueOf(item.qty())));
        }

        OutboundOrder order = new OutboundOrder();
        order.setOrderNo(Utils.bizNo("CK"));
        Long warehouseId = AuthContext.scope(req.warehouseId());
        if (warehouseId == null) {
            warehouseId = AuthContext.warehouseId();
        }
        order.setWarehouseId(warehouseId);
        order.setCustomer(req.customer());
        order.setStatus("待分配");
        order.setTotalQty(totalQty);
        order.setAmount(amount);
        order.setRemark(req.remark());
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        for (OutboundItemReq itemReq : req.items()) {
            Sku sku = skuMapper.selectById(itemReq.skuId());
            Location location = locationMapper.selectById(itemReq.locationId());
            if (location == null || !warehouseId.equals(location.getWarehouseId())) {
                throw new BizException("只能选择目标仓库的库位");
            }
            if (location.getStatus() == null || location.getStatus() != 1) {
                throw new BizException("库位 " + location.getCode() + " 已停用，不能出库");
            }
            int locked = inventoryMapper.lockQty(itemReq.skuId(), itemReq.locationId(), itemReq.qty());
            if (locked == 0) {
                throw new BizException("商品【" + sku.getGoodsName() + "】在所选库位可用库存不足，请调整数量");
            }
            OutboundItem item = new OutboundItem();
            item.setOrderId(order.getId());
            item.setSkuId(itemReq.skuId());
            item.setLocationId(itemReq.locationId());
            item.setQty(itemReq.qty());
            item.setPickedQty(0);
            // 下单时固化商品价格，后续调价不影响已创建单据的结算金额
            item.setPrice(sku.getPrice() == null ? BigDecimal.ZERO : sku.getPrice());
            itemMapper.insert(item);
        }
        operationLogService.record("出库", "创建出库单",
                "单号 " + order.getOrderNo() + "，客户 " + req.customer() + "，共 " + totalQty + " 件", warehouseId);
        return order.getId();
    }

    /**
     * 取消出库单：释放锁定库存。待分配可直接取消；拣货中取消视为缺货退单
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        OutboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("出库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的单据");
        }
        if (!"待分配".equals(order.getStatus()) && !"拣货中".equals(order.getStatus())) {
            throw new BizException("仅待分配或拣货中的出库单可取消");
        }
        for (OutboundItem item : itemMapper.selectList(new LambdaQueryWrapper<OutboundItem>()
                .eq(OutboundItem::getOrderId, id))) {
            inventoryMapper.unlockQty(item.getSkuId(), item.getLocationId(), item.getQty());
        }
        order.setStatus("已取消");
        orderMapper.updateById(order);
        // 波次内订单全部取消时，结束该波次，避免遗留空波次
        if (order.getWaveId() != null) {
            Long active = orderMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                    .eq(OutboundOrder::getWaveId, order.getWaveId())
                    .in(OutboundOrder::getStatus, "拣货中", "待出库", "已出库"));
            if (active == 0) {
                Wave wave = waveMapper.selectById(order.getWaveId());
                if (wave != null && !"已完成".equals(wave.getStatus()) && !"已取消".equals(wave.getStatus())) {
                    wave.setStatus("已取消");
                    wave.setFinishedAt(LocalDateTime.now());
                    waveMapper.updateById(wave);
                }
            }
        }
        operationLogService.record("出库", "取消出库单",
                "单号 " + order.getOrderNo() + "，已释放锁定库存", order.getWarehouseId());
    }

    public IPage<Map<String, Object>> waves(long page, long size, Long warehouseId) {
        return waveMapper.selectWavePage(new Page<>(page, size), AuthContext.scope(warehouseId));
    }

    public Map<String, Object> waveDetail(Long waveId) {
        Wave wave = waveMapper.selectById(waveId);
        if (wave == null) {
            throw new BizException("波次不存在");
        }
        if (!AuthContext.canAccess(wave.getWarehouseId())) {
            throw new BizException("无权查看其他仓库的波次");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("wave", wave);
        result.put("orders", orderMapper.selectWaveOrders(waveId, AuthContext.scopeWarehouseId()));
        result.put("items", waveMapper.selectWaveItems(waveId, AuthContext.scopeWarehouseId()));
        return result;
    }

    /**
     * 分配波次：同批次订单合并拣货
     */
    @Transactional(rollbackFor = Exception.class)
    public Long assignWave(WaveAssignReq req) {
        List<OutboundOrder> orders = new ArrayList<>();
        for (Long orderId : req.orderIds()) {
            OutboundOrder order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new BizException("出库单不存在：" + orderId);
            }
            if (!AuthContext.canAccess(order.getWarehouseId())) {
                throw new BizException("出库单 " + order.getOrderNo() + " 不属于本仓库");
            }
            if (!"待分配".equals(order.getStatus())) {
                throw new BizException("出库单 " + order.getOrderNo() + " 不是待分配状态");
            }
            orders.add(order);
        }
        // 超级管理员可跨仓查看，但波次仍需归属单一仓库
        Long warehouseId = AuthContext.isAdmin() ? orders.get(0).getWarehouseId() : AuthContext.warehouseId();
        for (OutboundOrder order : orders) {
            if (!warehouseId.equals(order.getWarehouseId())) {
                throw new BizException("同一个波次只能合并同一仓库的出库单");
            }
        }

        Long pickerId = req.pickerId();
        if (pickerId == null) {
            throw new BizException("请指定拣货员");
        }
        String pickerName = resolvePickerName(pickerId, warehouseId);

        Wave wave = new Wave();
        wave.setWaveNo(Utils.bizNo("BC"));
        wave.setWarehouseId(warehouseId);
        wave.setStatus("待拣货");
        wave.setPicker(pickerName);
        wave.setPickerId(pickerId);
        wave.setOrderCount(req.orderIds().size());
        wave.setCreatedAt(LocalDateTime.now());
        waveMapper.insert(wave);

        for (OutboundOrder order : orders) {
            order.setWaveId(wave.getId());
            order.setStatus("拣货中");
            orderMapper.updateById(order);
        }
        operationLogService.record("波次", "分配波次",
                "波次 " + wave.getWaveNo() + "，合并 " + orders.size() + " 张出库单，拣货员 " + pickerName, warehouseId);
        return wave.getId();
    }

    /**
     * 改派拣货员：仅待拣货波次可改派
     */
    @Transactional(rollbackFor = Exception.class)
    public void reassignWave(Long waveId, Long pickerId) {
        Wave wave = waveMapper.selectById(waveId);
        if (wave == null) {
            throw new BizException("波次不存在");
        }
        if (!AuthContext.canAccess(wave.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的波次");
        }
        if (!"待拣货".equals(wave.getStatus())) {
            throw new BizException("仅待拣货的波次可改派拣货员");
        }
        String pickerName = resolvePickerName(pickerId, wave.getWarehouseId());
        wave.setPickerId(pickerId);
        wave.setPicker(pickerName);
        waveMapper.updateById(wave);
        operationLogService.record("波次", "改派拣货员",
                "波次 " + wave.getWaveNo() + "，拣货员改为 " + pickerName, wave.getWarehouseId());
    }

    /**
     * 取消波次：订单回到待分配，已锁定库存保持不变
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelWave(Long waveId) {
        Wave wave = waveMapper.selectById(waveId);
        if (wave == null) {
            throw new BizException("波次不存在");
        }
        if (!AuthContext.canAccess(wave.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的波次");
        }
        if (!"待拣货".equals(wave.getStatus())) {
            throw new BizException("仅待拣货的波次可取消");
        }
        List<OutboundOrder> orders = orderMapper.selectList(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getWaveId, waveId)
                .eq(OutboundOrder::getStatus, "拣货中"));
        for (OutboundOrder order : orders) {
            order.setWaveId(null);
            order.setStatus("待分配");
            orderMapper.updateById(order);
        }
        wave.setStatus("已取消");
        wave.setFinishedAt(LocalDateTime.now());
        waveMapper.updateById(wave);
        operationLogService.record("波次", "取消波次",
                "波次 " + wave.getWaveNo() + "，释放 " + orders.size() + " 张出库单回待分配", wave.getWarehouseId());
    }

    /**
     * 撤销拣货并取消待出库订单：释放锁定库存，供仓管处理异常订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        OutboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("出库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的单据");
        }
        if (!"待出库".equals(order.getStatus())) {
            throw new BizException("仅待出库的单据可撤销拣货");
        }
        List<OutboundItem> items = itemMapper.selectList(new LambdaQueryWrapper<OutboundItem>()
                .eq(OutboundItem::getOrderId, id));
        for (OutboundItem item : items) {
            item.setPickedQty(0);
            itemMapper.updateById(item);
            inventoryMapper.unlockQty(item.getSkuId(), item.getLocationId(), item.getQty());
        }
        order.setStatus("已取消");
        orderMapper.updateById(order);
        closeWaveIfNeeded(order.getWaveId());
        operationLogService.record("出库", "撤销拣货并取消订单",
                "单号 " + order.getOrderNo() + "，已释放锁定库存", order.getWarehouseId());
    }

    /**
     * 批量取消待分配订单（用于锁库超时清理）
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchCancel(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BizException("请选择要取消的出库单");
        }
        // 先整体校验，避免部分取消后才发现状态不符
        for (Long id : ids) {
            OutboundOrder order = orderMapper.selectById(id);
            if (order == null) {
                throw new BizException("出库单不存在：" + id);
            }
            if (!AuthContext.canAccess(order.getWarehouseId())) {
                throw new BizException("无权操作其他仓库的单据");
            }
            if (!"待分配".equals(order.getStatus())) {
                throw new BizException("出库单 " + order.getOrderNo() + " 不是待分配状态，无法批量取消");
            }
        }
        for (Long id : ids) {
            cancel(id);
        }
        return ids.size();
    }

    /**
     * 波次内订单全部结束后收尾：有已出库订单视为完成，否则视为取消
     */
    private void closeWaveIfNeeded(Long waveId) {
        if (waveId == null) {
            return;
        }
        Long remaining = orderMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getWaveId, waveId)
                .notIn(OutboundOrder::getStatus, "已出库", "已取消"));
        if (remaining > 0) {
            return;
        }
        Wave wave = waveMapper.selectById(waveId);
        if (wave == null || "已完成".equals(wave.getStatus()) || "已取消".equals(wave.getStatus())) {
            return;
        }
        long shipped = orderMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getWaveId, waveId)
                .eq(OutboundOrder::getStatus, "已出库"));
        wave.setStatus(shipped > 0 ? "已完成" : "已取消");
        wave.setFinishedAt(LocalDateTime.now());
        waveMapper.updateById(wave);
    }

    /**
     * 校验拣货员：必须启用、属于该仓库且具备拣货权限
     */
    private String resolvePickerName(Long pickerId, Long warehouseId) {
        User picker = userMapper.selectById(pickerId);
        if (picker == null || picker.getStatus() == null || picker.getStatus() != 1) {
            throw new BizException("拣货员账号不存在或已停用");
        }
        if (!warehouseId.equals(picker.getWarehouseId())) {
            throw new BizException("拣货员必须属于该波次所在仓库");
        }
        if (!roleService.has(picker.getRole(), "wave:pick")) {
            throw new BizException("所选账号没有拣货权限");
        }
        return StringUtils.hasText(picker.getRealName()) ? picker.getRealName() : picker.getUsername();
    }

    /**
     * 提交拣货结果
     */
    @Transactional(rollbackFor = Exception.class)
    public void pick(PickReq req) {
        Wave wave = waveMapper.selectById(req.waveId());
        if (wave == null) {
            throw new BizException("波次不存在");
        }
        if (!AuthContext.canAccess(wave.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的波次");
        }
        if (!"待拣货".equals(wave.getStatus())) {
            throw new BizException("当前波次不是待拣货状态");
        }
        requireWavePicker(wave);

        // 波次内未取消订单的全部明细必须一次性完整提交，避免漏拣
        List<OutboundOrder> activeOrders = orderMapper.selectList(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getWaveId, wave.getId())
                .ne(OutboundOrder::getStatus, "已取消"));
        if (activeOrders.isEmpty()) {
            throw new BizException("波次内订单均已取消，无需拣货");
        }
        List<Long> orderIds = activeOrders.stream().map(OutboundOrder::getId).toList();
        List<OutboundItem> requiredItems = itemMapper.selectList(new LambdaQueryWrapper<OutboundItem>()
                .in(OutboundItem::getOrderId, orderIds));
        Map<Long, OutboundItem> itemMap = new LinkedHashMap<>();
        requiredItems.forEach(item -> itemMap.put(item.getId(), item));

        Set<Long> submitted = new LinkedHashSet<>();
        for (PickItemReq pickItem : req.items()) {
            if (!submitted.add(pickItem.itemId())) {
                throw new BizException("拣货明细重复提交：" + pickItem.itemId());
            }
            OutboundItem item = itemMap.get(pickItem.itemId());
            if (item == null) {
                throw new BizException("拣货明细不属于当前波次：" + pickItem.itemId());
            }
            if (!pickItem.pickedQty().equals(item.getQty())) {
                throw new BizException("存在缺货明细：请先在出库列表取消对应的「拣货中」订单，再提交拣货");
            }
        }
        if (submitted.size() != itemMap.size()) {
            throw new BizException("请完整提交本波次全部拣货明细，缺少 " + (itemMap.size() - submitted.size()) + " 条");
        }
        for (OutboundItem item : requiredItems) {
            item.setPickedQty(item.getQty());
            itemMapper.updateById(item);
        }
        // 波次下仍处于拣货中的订单进入待出库
        for (OutboundOrder order : activeOrders) {
            if ("拣货中".equals(order.getStatus())) {
                order.setStatus("待出库");
                orderMapper.updateById(order);
            }
        }
        wave.setStatus("已拣货");
        wave.setFinishedAt(LocalDateTime.now());
        waveMapper.updateById(wave);
        operationLogService.record("波次", "提交拣货",
                "波次 " + wave.getWaveNo() + " 拣货完成", wave.getWarehouseId());
    }

    /**
     * 拣货员只能操作指派给自己的波次；仓库管理员与跨仓角色可代拣
     */
    private void requireWavePicker(Wave wave) {
        AuthContext.LoginUser current = AuthContext.get();
        if (current == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        if (wave.getPickerId() == null || AuthContext.isAdmin()) {
            return;
        }
        if (roleService.has(current.role(), "warehouse:manage")
                || roleService.has(current.role(), "outbound:ship")) {
            return;
        }
        if (!wave.getPickerId().equals(current.id())) {
            throw new BizException("该波次已指派给其他拣货员，当前账号无权拣货");
        }
    }

    /**
     * 出库确认：扣减库存 + 生成结算单 + 波次完成判断
     */
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long id) {
        OutboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("出库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的单据");
        }
        if (!"待出库".equals(order.getStatus())) {
            throw new BizException("仅待出库的单据可执行出库确认");
        }
        List<Map<String, Object>> items = orderMapper.selectItems(id);
        BigDecimal amount = BigDecimal.ZERO;
        for (Map<String, Object> row : items) {
            Long skuId = ((Number) row.get("skuId")).longValue();
            Long locationId = ((Number) row.get("locationId")).longValue();
            Location shipLocation = locationMapper.selectById(locationId);
            if (shipLocation == null || shipLocation.getStatus() == null || shipLocation.getStatus() != 1) {
                throw new BizException("库位 " + (shipLocation == null ? locationId : shipLocation.getCode())
                        + " 已停用，不能出库");
            }
            int qty = ((Number) row.get("qty")).intValue();
            Object pickedObj = row.get("pickedQty");
            int picked = pickedObj == null ? 0 : ((Number) pickedObj).intValue();
            Object priceObj = row.get("price");
            BigDecimal price = priceObj == null ? BigDecimal.ZERO : new BigDecimal(priceObj.toString());
            amount = amount.add(price.multiply(BigDecimal.valueOf(picked)));
            if (picked > 0) {
                Inventory beforeInventory = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getSkuId, skuId)
                        .eq(Inventory::getLocationId, locationId));
                int beforeQty = beforeInventory == null ? 0 : beforeInventory.getQty();
                int deducted = inventoryMapper.deductQty(skuId, locationId, picked);
                if (deducted == 0) {
                    // 库存不足（含并发变动），抛异常回滚整个出库确认，避免未扣库存却已出库/已结算
                    throw new BizException("商品库存不足，出库确认失败，请刷新后重试");
                }
                // 按效期先进先出扣减批次库存
                deductBatches(skuId, locationId, picked);
                inventoryFlowService.record(order.getWarehouseId(), skuId, locationId, "出库",
                        order.getOrderNo(), -picked, beforeQty, beforeQty - picked, null,
                        "出库确认：" + order.getCustomer());
            }
            if (qty > picked) {
                inventoryMapper.unlockQty(skuId, locationId, qty - picked);
            }
        }
        order.setStatus("已出库");
        order.setShippedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        operationLogService.record("出库", "出库确认",
                "单号 " + order.getOrderNo() + "，结算金额 ¥" + amount, order.getWarehouseId());

        if (settlementMapper.selectOne(new LambdaQueryWrapper<Settlement>()
                .eq(Settlement::getBizNo, order.getOrderNo())) == null) {
            Settlement settlement = new Settlement();
            settlement.setBizNo(order.getOrderNo());
            settlement.setBizType("出库结算");
            settlement.setAmount(amount);
            settlement.setStatus("待结算");
            settlement.setCreatedAt(LocalDateTime.now());
            settlementMapper.insert(settlement);
        }

        if (order.getWaveId() != null) {
            long unfinished = orderMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                    .eq(OutboundOrder::getWaveId, order.getWaveId())
                    .notIn(OutboundOrder::getStatus, "已出库", "已取消"));
            if (unfinished == 0) {
                Wave wave = waveMapper.selectById(order.getWaveId());
                if (wave != null) {
                    wave.setStatus("已完成");
                    wave.setFinishedAt(LocalDateTime.now());
                    waveMapper.updateById(wave);
                }
            }
        }
    }

    /**
     * 批次出库：按到期日、入库顺序先进先出扣减；无批次记录时跳过（兼容历史数据）
     */
    private void deductBatches(Long skuId, Long locationId, int qty) {
        if (qty <= 0) {
            return;
        }
        List<InventoryBatch> batches = batchMapper.selectList(new LambdaQueryWrapper<InventoryBatch>()
                .eq(InventoryBatch::getSkuId, skuId)
                .eq(InventoryBatch::getLocationId, locationId)
                .gt(InventoryBatch::getQty, 0)
                .last("ORDER BY (expire_date IS NULL), expire_date, id"));
        int remaining = qty;
        for (InventoryBatch batch : batches) {
            if (remaining <= 0) {
                break;
            }
            int take = Math.min(batch.getQty(), remaining);
            if (take <= 0) {
                continue;
            }
            int affected = batchMapper.decreaseQty(batch.getId(), take);
            if (affected == 0) {
                // 并发导致余额变动，重读后重试一次，避免先查后写的丢失更新
                InventoryBatch fresh = batchMapper.selectById(batch.getId());
                if (fresh == null || fresh.getQty() <= 0) {
                    continue;
                }
                take = Math.min(fresh.getQty(), remaining);
                if (take <= 0 || batchMapper.decreaseQty(batch.getId(), take) == 0) {
                    continue;
                }
            }
            remaining -= take;
        }
    }
}
