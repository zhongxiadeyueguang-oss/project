package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.BizException;
import com.wms.common.AuthContext;
import com.wms.common.Utils;
import com.wms.dto.OrderDtos.InboundCreateReq;
import com.wms.dto.OrderDtos.InboundItemReq;
import com.wms.entity.*;
import com.wms.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InboundService {

    private final InboundOrderMapper orderMapper;
    private final InboundItemMapper itemMapper;
    private final SupplierMapper supplierMapper;
    private final InventoryMapper inventoryMapper;
    private final InventoryBatchMapper batchMapper;
    private final SkuMapper skuMapper;
    private final LocationMapper locationMapper;
    private final OperationLogService operationLogService;
    private final InventoryFlowService inventoryFlowService;

    public IPage<Map<String, Object>> page(long page, long size, String kw, String status, String type, Long warehouseId) {
        return orderMapper.selectOrderPage(new Page<>(page, size), kw, status, type, AuthContext.scope(warehouseId));
    }

    public Map<String, Object> detail(Long id) {
        InboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("入库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权查看其他仓库的单据");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", order);
        Supplier supplier = supplierMapper.selectById(order.getSupplierId());
        result.put("supplierName", supplier == null ? "-" : supplier.getName());
        result.put("items", orderMapper.selectItems(id));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(InboundCreateReq req) {
        int totalQty = req.items().stream().mapToInt(InboundItemReq::qty).sum();
        Long warehouseId = AuthContext.scope(req.warehouseId());
        if (warehouseId == null) {
            warehouseId = AuthContext.warehouseId();
        }
        InboundOrder order = new InboundOrder();
        order.setOrderNo(Utils.bizNo("RK"));
        order.setWarehouseId(warehouseId);
        order.setSupplierId(req.supplierId());
        order.setType(req.type() == null || req.type().isBlank() ? "采购入库" : req.type());
        order.setStatus("待入库");
        order.setTotalQty(totalQty);
        order.setRemark(req.remark());
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        for (InboundItemReq itemReq : req.items()) {
            Sku sku = skuMapper.selectById(itemReq.skuId());
            if (sku == null) {
                throw new BizException("商品不存在：" + itemReq.skuId());
            }
            Location location = locationMapper.selectById(itemReq.locationId());
            if (location == null || !warehouseId.equals(location.getWarehouseId())) {
                throw new BizException("只能选择目标仓库的库位");
            }
            if (location.getStatus() == null || location.getStatus() != 1) {
                throw new BizException("库位 " + location.getCode() + " 已停用，不能入库");
            }
            InboundItem item = new InboundItem();
            item.setOrderId(order.getId());
            item.setSkuId(itemReq.skuId());
            item.setLocationId(itemReq.locationId());
            item.setQty(itemReq.qty());
            item.setBatchNo(itemReq.batchNo());
            item.setProductionDate(itemReq.productionDate());
            item.setExpireDate(itemReq.expireDate());
            itemMapper.insert(item);
        }
        operationLogService.record("入库", "创建入库单",
                "单号 " + order.getOrderNo() + "，共 " + totalQty + " 件", warehouseId);
        return order.getId();
    }

    /**
     * 入库确认：增加实时库存 + 写批次库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        InboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("入库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的单据");
        }
        if (!"待入库".equals(order.getStatus())) {
            throw new BizException("当前状态不允许确认入库");
        }
        List<InboundItem> items = itemMapper.selectList(new LambdaQueryWrapper<InboundItem>()
                .eq(InboundItem::getOrderId, id));
        for (InboundItem item : items) {
            Long skuId = item.getSkuId();
            Long locationId = item.getLocationId();
            int qty = item.getQty();

            Location location = locationMapper.selectById(locationId);
            if (location == null) {
                throw new BizException("库位不存在：" + locationId);
            }
            if (location.getStatus() == null || location.getStatus() != 1) {
                throw new BizException("库位 " + location.getCode() + " 已停用，不能入库");
            }
            // 入库容量校验：库位现有库存 + 本单数量不能超过容量
            if (location.getCapacity() != null && location.getCapacity() > 0) {
                int occupied = inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>()
                                .eq(Inventory::getLocationId, locationId))
                        .stream().mapToInt(i -> i.getQty() == null ? 0 : i.getQty()).sum();
                if (occupied + qty > location.getCapacity()) {
                    throw new BizException("库位 " + location.getCode() + " 容量不足，剩余可入库 "
                            + (location.getCapacity() - occupied) + " 件");
                }
            }

            Inventory beforeInventory = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                    .eq(Inventory::getSkuId, skuId)
                    .eq(Inventory::getLocationId, locationId));
            int beforeQty = beforeInventory == null ? 0 : beforeInventory.getQty();
            String batchNo = item.getBatchNo();
            if ((batchNo == null || batchNo.isBlank())
                    && (item.getProductionDate() != null || item.getExpireDate() != null)) {
                // 有日期但未填批次号时自动生成批次，避免效期信息丢失
                java.time.LocalDate base = item.getProductionDate() != null
                        ? item.getProductionDate() : item.getExpireDate();
                batchNo = "AUTO" + base.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" + skuId;
            }

            int updated = inventoryMapper.increaseQty(skuId, locationId, qty);
            if (updated == 0) {
                Inventory inventory = new Inventory();
                inventory.setSkuId(skuId);
                inventory.setLocationId(locationId);
                inventory.setQty(qty);
                inventory.setLockedQty(0);
                inventory.setVersion(0);
                inventoryMapper.insert(inventory);
            }
            if (batchNo != null && !batchNo.isBlank()) {
                // 原子 upsert：不存在插入，存在则累加，避免并发先查后写的丢失更新
                batchMapper.upsertIncrease(skuId, locationId, batchNo,
                        item.getProductionDate(), item.getExpireDate(), qty);
            }
            inventoryFlowService.record(order.getWarehouseId(), skuId, locationId, "入库",
                    order.getOrderNo(), qty, beforeQty, beforeQty + qty, batchNo, "确认入库");
        }
        order.setStatus("已入库");
        order.setFinishedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        operationLogService.record("入库", "确认入库",
                "单号 " + order.getOrderNo() + "，共 " + order.getTotalQty() + " 件", order.getWarehouseId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        InboundOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("入库单不存在");
        }
        if (!AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的单据");
        }
        if (!"待入库".equals(order.getStatus())) {
            throw new BizException("当前状态不允许取消");
        }
        order.setStatus("已取消");
        orderMapper.updateById(order);
        operationLogService.record("入库", "取消入库单",
                "单号 " + order.getOrderNo(), order.getWarehouseId());
    }
}
