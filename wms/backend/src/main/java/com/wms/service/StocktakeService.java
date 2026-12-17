package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.common.Utils;
import com.wms.dto.StocktakeDtos.CreateReq;
import com.wms.dto.StocktakeDtos.ItemReq;
import com.wms.dto.StocktakeDtos.SubmitReq;
import com.wms.entity.Inventory;
import com.wms.entity.InventoryBatch;
import com.wms.entity.Location;
import com.wms.entity.Stocktake;
import com.wms.mapper.InventoryBatchMapper;
import com.wms.mapper.InventoryMapper;
import com.wms.mapper.LocationMapper;
import com.wms.mapper.StocktakeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StocktakeService {

    private final StocktakeMapper stocktakeMapper;
    private final InventoryMapper inventoryMapper;
    private final InventoryBatchMapper inventoryBatchMapper;
    private final LocationMapper locationMapper;
    private final OperationLogService operationLogService;
    private final InventoryFlowService inventoryFlowService;

    public IPage<Map<String, Object>> page(long page, long size, String kw, String status, Long warehouseId) {
        return stocktakeMapper.selectPage(new Page<>(page, size), kw, status, AuthContext.scope(warehouseId));
    }

    /**
     * 盘点计划全部明细：整计划录入实盘时用于一次性展示
     */
    public List<Map<String, Object>> planDetail(String planNo) {
        List<Map<String, Object>> rows = stocktakeMapper.selectPlan(planNo);
        if (rows.isEmpty()) {
            throw new BizException("盘点计划不存在");
        }
        Long warehouseId = ((Number) rows.get(0).get("warehouseId")).longValue();
        if (!AuthContext.canAccess(warehouseId)) {
            throw new BizException("无权查看其他仓库的盘点计划");
        }
        return rows;
    }

    /**
     * 按库位生成盘点计划：快照当前系统库存
     */
    @Transactional(rollbackFor = Exception.class)
    public int create(CreateReq req) {
        Location location = locationMapper.selectById(req.locationId());
        if (location == null) {
            throw new BizException("库位不存在");
        }
        if (!AuthContext.canAccess(location.getWarehouseId())) {
            throw new BizException("只能盘点当前账号可访问仓库的库位");
        }
        Long pending = stocktakeMapper.selectCount(new LambdaQueryWrapper<Stocktake>()
                .eq(Stocktake::getLocationId, req.locationId())
                .eq(Stocktake::getStatus, "待盘点"));
        if (pending > 0) {
            throw new BizException("该库位已有待盘点计划，请先完成或取消后再生成");
        }
        List<Inventory> inventories = inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getLocationId, req.locationId()));
        if (inventories.isEmpty()) {
            throw new BizException("该库位暂无库存，无需盘点");
        }
        String planNo = Utils.bizNo("PD");
        for (Inventory inventory : inventories) {
            Stocktake stocktake = new Stocktake();
            stocktake.setPlanNo(planNo);
            stocktake.setLocationId(inventory.getLocationId());
            stocktake.setSkuId(inventory.getSkuId());
            stocktake.setSystemQty(inventory.getQty());
            stocktake.setStatus("待盘点");
            stocktake.setCreatedAt(LocalDateTime.now());
            stocktakeMapper.insert(stocktake);
        }
        operationLogService.record("盘点", "生成盘点计划",
                "计划 " + planNo + "，库位 " + location.getCode() + "，共 " + inventories.size() + " 条明细",
                location.getWarehouseId());
        return inventories.size();
    }

    /**
     * 提交盘点结果：整计划一次提交；差异按「实盘 - 当前库存」计算，避免并发操作导致覆盖
     */
    @Transactional(rollbackFor = Exception.class)
    public int submit(SubmitReq req) {
        List<Stocktake> planRows = stocktakeMapper.selectList(new LambdaQueryWrapper<Stocktake>()
                .eq(Stocktake::getPlanNo, req.planNo()));
        if (planRows.isEmpty()) {
            throw new BizException("盘点计划不存在");
        }
        Map<Long, Stocktake> planMap = new HashMap<>();
        for (Stocktake row : planRows) {
            if (!"待盘点".equals(row.getStatus())) {
                throw new BizException("盘点计划已处理或已取消，请刷新后重试");
            }
            planMap.put(row.getId(), row);
        }

        Map<Long, Integer> actualMap = new HashMap<>();
        for (ItemReq item : req.items()) {
            if (!planMap.containsKey(item.id())) {
                throw new BizException("盘点明细不属于该计划：" + item.id());
            }
            if (actualMap.putIfAbsent(item.id(), item.actualQty()) != null) {
                throw new BizException("盘点明细重复提交：" + item.id());
            }
        }
        if (actualMap.size() != planMap.size()) {
            throw new BizException("请一次性提交该计划全部 " + planMap.size() + " 条明细，不支持部分提交");
        }

        int adjusted = 0;
        Long warehouseId = null;
        for (Stocktake stocktake : planRows) {
            Location location = locationMapper.selectById(stocktake.getLocationId());
            if (location == null || !AuthContext.canAccess(location.getWarehouseId())) {
                throw new BizException("无权处理其他仓库的盘点单");
            }
            if (location.getStatus() == null || location.getStatus() != 1) {
                throw new BizException("库位 " + location.getCode() + " 已停用，不能盘点调整库存");
            }
            warehouseId = location.getWarehouseId();
            int actualQty = actualMap.get(stocktake.getId());
            Inventory inventory = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                    .eq(Inventory::getSkuId, stocktake.getSkuId())
                    .eq(Inventory::getLocationId, stocktake.getLocationId()));
            int currentQty = inventory == null ? 0 : inventory.getQty();
            int lockedQty = inventory == null || inventory.getLockedQty() == null ? 0 : inventory.getLockedQty();
            if (actualQty < lockedQty) {
                throw new BizException("实盘数量不能小于该库位已锁定库存 " + lockedQty
                        + " 件，请先处理对应出库单");
            }
            int diff = actualQty - currentQty;
            stocktake.setActualQty(actualQty);
            stocktake.setDiff(diff);
            stocktake.setStatus("已盘点");
            stocktake.setFinishedAt(LocalDateTime.now());
            stocktakeMapper.updateById(stocktake);

            if (diff != 0) {
                if (inventory == null) {
                    // 盘盈建新库存前，复用入库的容量校验，避免绕过库位容量限制
                    if (location.getCapacity() != null && location.getCapacity() > 0
                            && actualQty > location.getCapacity()) {
                        throw new BizException("库位 " + location.getCode() + " 容量不足，最多可存 "
                                + location.getCapacity() + " 件");
                    }
                    Inventory created = new Inventory();
                    created.setSkuId(stocktake.getSkuId());
                    created.setLocationId(stocktake.getLocationId());
                    created.setQty(actualQty);
                    created.setLockedQty(0);
                    created.setVersion(0);
                    inventoryMapper.insert(created);
                } else {
                    int updated = inventoryMapper.adjustQtyBy(stocktake.getSkuId(),
                            stocktake.getLocationId(), diff);
                    if (updated == 0) {
                        throw new BizException("盘点期间库存发生变动，请刷新后重试");
                    }
                }
                syncBatches(stocktake.getSkuId(), stocktake.getLocationId(), actualQty);
                inventoryFlowService.record(warehouseId, stocktake.getSkuId(), stocktake.getLocationId(),
                        "盘点调整", stocktake.getPlanNo(), diff, currentQty, actualQty, null,
                        "盘点差异调整");
                adjusted++;
            }
        }
        operationLogService.record("盘点", "提交盘点",
                "计划 " + req.planNo() + "，整单提交 " + req.items().size() + " 条实盘，修正 " + adjusted + " 条差异",
                warehouseId);
        return adjusted;
    }

    /**
     * 取消盘点计划：仅取消仍处于待盘点的明细
     */
    @Transactional(rollbackFor = Exception.class)
    public int cancelPlan(String planNo) {
        List<Stocktake> rows = stocktakeMapper.selectList(new LambdaQueryWrapper<Stocktake>()
                .eq(Stocktake::getPlanNo, planNo));
        if (rows.isEmpty()) {
            throw new BizException("盘点计划不存在");
        }
        int canceled = 0;
        Long warehouseId = null;
        for (Stocktake row : rows) {
            Location location = locationMapper.selectById(row.getLocationId());
            if (location == null || !AuthContext.canAccess(location.getWarehouseId())) {
                throw new BizException("无权处理其他仓库的盘点计划");
            }
            warehouseId = location.getWarehouseId();
            if ("待盘点".equals(row.getStatus())) {
                row.setStatus("已取消");
                row.setFinishedAt(LocalDateTime.now());
                stocktakeMapper.updateById(row);
                canceled++;
            }
        }
        if (canceled == 0) {
            throw new BizException("该计划已全部处理，无法取消");
        }
        operationLogService.record("盘点", "取消盘点计划",
                "计划 " + planNo + "，取消 " + canceled + " 条待盘点明细", warehouseId);
        return canceled;
    }

    /**
     * 盘点差异同步批次：盘亏按效期先进先出扣减，盘盈补入最早到期批次；无到期日批次排最后
     */
    private void syncBatches(Long skuId, Long locationId, int targetQty) {
        List<InventoryBatch> batches = inventoryBatchMapper.selectList(new LambdaQueryWrapper<InventoryBatch>()
                .eq(InventoryBatch::getSkuId, skuId)
                .eq(InventoryBatch::getLocationId, locationId));
        if (batches.isEmpty()) {
            return;
        }
        batches.sort((a, b) -> {
            if (a.getExpireDate() == null && b.getExpireDate() == null) {
                return Long.compare(a.getId(), b.getId());
            }
            if (a.getExpireDate() == null) {
                return 1;
            }
            if (b.getExpireDate() == null) {
                return -1;
            }
            int cmp = a.getExpireDate().compareTo(b.getExpireDate());
            return cmp != 0 ? cmp : Long.compare(a.getId(), b.getId());
        });
        int total = batches.stream().mapToInt(b -> b.getQty() == null ? 0 : b.getQty()).sum();
        int diff = targetQty - total;
        if (diff == 0) {
            return;
        }
        if (diff > 0) {
            // 盘盈：原子累加到最早到期批次，避免先查后写丢失更新
            inventoryBatchMapper.increaseQty(batches.get(0).getId(), diff);
            return;
        }
        int remaining = -diff;
        for (InventoryBatch batch : batches) {
            if (remaining <= 0) {
                break;
            }
            int take = Math.min(batch.getQty() == null ? 0 : batch.getQty(), remaining);
            if (take <= 0) {
                continue;
            }
            int affected = inventoryBatchMapper.decreaseQty(batch.getId(), take);
            if (affected == 0) {
                // 并发变动，重读后重试一次
                InventoryBatch fresh = inventoryBatchMapper.selectById(batch.getId());
                if (fresh == null || fresh.getQty() == null || fresh.getQty() <= 0) {
                    continue;
                }
                take = Math.min(fresh.getQty(), remaining);
                if (take <= 0 || inventoryBatchMapper.decreaseQty(batch.getId(), take) == 0) {
                    continue;
                }
            }
            remaining -= take;
            // 扣减后若该批次归零则删除；重读确认，避免并发放大后误删
            InventoryBatch after = inventoryBatchMapper.selectById(batch.getId());
            if (after != null && after.getQty() != null && after.getQty() == 0) {
                inventoryBatchMapper.deleteById(batch.getId());
            }
        }
    }
}
