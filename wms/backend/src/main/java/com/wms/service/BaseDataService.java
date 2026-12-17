package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.entity.*;
import com.wms.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BaseDataService {

    private final WarehouseMapper warehouseMapper;
    private final LocationMapper locationMapper;
    private final SkuMapper skuMapper;
    private final SupplierMapper supplierMapper;
    private final InventoryMapper inventoryMapper;
    private final InboundItemMapper inboundItemMapper;
    private final InboundOrderMapper inboundOrderMapper;
    private final OutboundItemMapper outboundItemMapper;
    private final OutboundOrderMapper outboundOrderMapper;
    private final InventoryBatchMapper inventoryBatchMapper;
    private final StocktakeMapper stocktakeMapper;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final OperationLogService operationLogService;

    public List<Warehouse> warehouses() {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<Warehouse>().orderByAsc(Warehouse::getId);
        if (!AuthContext.isAdmin()) {
            wrapper.eq(Warehouse::getId, AuthContext.warehouseId());
        }
        return warehouseMapper.selectList(wrapper);
    }

    public List<Location> locations(Long warehouseId, String zone, Boolean includeDisabled) {
        Long scoped = AuthContext.isAdmin() && warehouseId != null ? warehouseId : AuthContext.warehouseId();
        boolean all = Boolean.TRUE.equals(includeDisabled);
        return locationMapper.selectList(new LambdaQueryWrapper<Location>()
                .eq(Location::getWarehouseId, scoped)
                .eq(StringUtils.hasText(zone), Location::getZone, zone)
                .eq(!all, Location::getStatus, 1)
                .orderByAsc(Location::getZone).orderByAsc(Location::getCode));
    }

    public IPage<Sku> skuPage(long page, long size, String kw, String category) {
        return skuMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Sku>()
                .and(StringUtils.hasText(kw), w -> w.like(Sku::getSkuCode, kw).or().like(Sku::getGoodsName, kw))
                .eq(StringUtils.hasText(category), Sku::getCategory, category)
                .orderByAsc(Sku::getSkuCode));
    }

    public List<Sku> skus() {
        return skuMapper.selectList(new LambdaQueryWrapper<Sku>()
                .eq(Sku::getStatus, 1).orderByAsc(Sku::getSkuCode));
    }

    public List<Supplier> suppliers() {
        return supplierMapper.selectList(new LambdaQueryWrapper<Supplier>().orderByAsc(Supplier::getId));
    }

    public void saveSku(Sku sku) {
        boolean create = sku.getId() == null;
        if (create) {
            Long exists = skuMapper.selectCount(new LambdaQueryWrapper<Sku>()
                    .eq(Sku::getSkuCode, sku.getSkuCode()));
            if (exists > 0) {
                throw new BizException("SKU 编码已存在");
            }
            if (sku.getStatus() == null) {
                sku.setStatus(1);
            }
            skuMapper.insert(sku);
        } else {
            Long dup = skuMapper.selectCount(new LambdaQueryWrapper<Sku>()
                    .eq(Sku::getSkuCode, sku.getSkuCode())
                    .ne(Sku::getId, sku.getId()));
            if (dup > 0) {
                throw new BizException("SKU 编码已被其他商品使用");
            }
            skuMapper.updateById(sku);
        }
        operationLogService.record("系统", create ? "新增商品" : "编辑商品",
                "SKU " + sku.getSkuCode() + "（" + sku.getGoodsName() + "）");
    }

    public void deleteSku(Long id) {
        Long used = inventoryMapper.selectCount(new LambdaQueryWrapper<Inventory>().eq(Inventory::getSkuId, id));
        if (used == 0) {
            used = inboundItemMapper.selectCount(new LambdaQueryWrapper<InboundItem>().eq(InboundItem::getSkuId, id))
                    + outboundItemMapper.selectCount(new LambdaQueryWrapper<OutboundItem>().eq(OutboundItem::getSkuId, id));
        }
        if (used > 0) {
            throw new BizException("该商品已有库存或单据记录，不能删除");
        }
        Long batches = inventoryBatchMapper.selectCount(new LambdaQueryWrapper<InventoryBatch>()
                .eq(InventoryBatch::getSkuId, id));
        if (batches > 0) {
            throw new BizException("该商品存在批次库存记录，不能删除");
        }
        Long stocktakes = stocktakeMapper.selectCount(new LambdaQueryWrapper<Stocktake>()
                .eq(Stocktake::getSkuId, id));
        if (stocktakes > 0) {
            throw new BizException("该商品存在盘点历史记录，不能删除");
        }
        Sku sku = skuMapper.selectById(id);
        skuMapper.deleteById(id);
        operationLogService.record("系统", "删除商品",
                sku == null ? "SKU ID " + id : "SKU " + sku.getSkuCode() + "（" + sku.getGoodsName() + "）");
    }

    public void saveSupplier(Supplier supplier) {
        if (!StringUtils.hasText(supplier.getCode()) || !StringUtils.hasText(supplier.getName())) {
            throw new BizException("供应商编码与名称不能为空");
        }
        Long dup = supplierMapper.selectCount(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getCode, supplier.getCode())
                .ne(supplier.getId() != null, Supplier::getId, supplier.getId()));
        if (dup > 0) {
            throw new BizException("供应商编码已存在");
        }
        boolean create = supplier.getId() == null;
        if (create) {
            supplierMapper.insert(supplier);
        } else {
            supplierMapper.updateById(supplier);
        }
        operationLogService.record("系统", create ? "新增供应商" : "编辑供应商",
                supplier.getCode() + "（" + supplier.getName() + "）");
    }

    public void deleteSupplier(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        Long orders = inboundOrderMapper.selectCount(new LambdaQueryWrapper<InboundOrder>()
                .eq(InboundOrder::getSupplierId, id));
        if (orders > 0) {
            throw new BizException("该供应商已被入库单引用，不能删除");
        }
        supplierMapper.deleteById(id);
        operationLogService.record("系统", "删除供应商",
                supplier == null ? "供应商 ID " + id : supplier.getCode() + "（" + supplier.getName() + "）");
    }

    public void saveWarehouse(Warehouse warehouse) {
        if (!AuthContext.isAdmin()) {
            if (warehouse.getId() == null || !AuthContext.warehouseId().equals(warehouse.getId())) {
                throw new BizException("仅管理员可维护仓库信息");
            }
        }
        if (!StringUtils.hasText(warehouse.getCode()) || !StringUtils.hasText(warehouse.getName())) {
            throw new BizException("仓库编码与名称不能为空");
        }
        Long dup = warehouseMapper.selectCount(new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getCode, warehouse.getCode())
                .ne(warehouse.getId() != null, Warehouse::getId, warehouse.getId()));
        if (dup > 0) {
            throw new BizException("仓库编码已存在");
        }
        if (warehouse.getManagerId() != null) {
            if (warehouse.getId() == null) {
                throw new BizException("请先保存仓库，再指定负责人");
            }
            User manager = userMapper.selectById(warehouse.getManagerId());
            if (manager == null || manager.getStatus() == null || manager.getStatus() != 1) {
                throw new BizException("负责人账号不存在或已停用");
            }
            if (!warehouse.getId().equals(manager.getWarehouseId())) {
                throw new BizException("负责人必须属于本仓库");
            }
            if (!roleService.has(manager.getRole(), "warehouse:manage")) {
                throw new BizException("所选账号没有仓库负责人权限");
            }
            Long taken = warehouseMapper.selectCount(new LambdaQueryWrapper<Warehouse>()
                    .eq(Warehouse::getManagerId, warehouse.getManagerId())
                    .ne(warehouse.getId() != null, Warehouse::getId, warehouse.getId()));
            if (taken > 0) {
                throw new BizException("该账号已负责其他仓库，一个账号只能负责一个仓库");
            }
            warehouse.setManager(StringUtils.hasText(manager.getRealName())
                    ? manager.getRealName() : manager.getUsername());
        }
        if (warehouse.getId() == null) {
            warehouseMapper.insert(warehouse);
        } else {
            warehouseMapper.updateById(warehouse);
            if (warehouse.getManagerId() == null) {
                // updateById 默认忽略 null 字段，这里显式清空负责人
                warehouseMapper.update(null, new LambdaUpdateWrapper<Warehouse>()
                        .eq(Warehouse::getId, warehouse.getId())
                        .set(Warehouse::getManagerId, null)
                        .set(Warehouse::getManager, null));
            }
        }
        operationLogService.record("系统", "保存仓库",
                warehouse.getCode() + "（" + warehouse.getName() + "）", warehouse.getId());
    }

    public void deleteWarehouse(Long id) {
        if (!AuthContext.isAdmin()) {
            throw new BizException("仅管理员可删除仓库");
        }
        Long locations = locationMapper.selectCount(new LambdaQueryWrapper<Location>()
                .eq(Location::getWarehouseId, id));
        if (locations > 0) {
            throw new BizException("该仓库下还有库位，不能删除");
        }
        Long users = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getWarehouseId, id));
        if (users > 0) {
            throw new BizException("该仓库下还有绑定账号，不能删除");
        }
        Long orders = inboundOrderMapper.selectCount(new LambdaQueryWrapper<InboundOrder>()
                .eq(InboundOrder::getWarehouseId, id))
                + outboundOrderMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getWarehouseId, id));
        if (orders > 0) {
            throw new BizException("该仓库已有入库或出库单据，不能删除");
        }
        warehouseMapper.deleteById(id);
        operationLogService.record("系统", "删除仓库", "仓库 ID " + id, id);
    }

    public void saveLocation(Location location) {
        Long scoped = AuthContext.isAdmin() && location.getWarehouseId() != null
                ? location.getWarehouseId() : AuthContext.warehouseId();
        location.setWarehouseId(scoped);
        if (!StringUtils.hasText(location.getCode())) {
            throw new BizException("库位编码不能为空");
        }
        Long dup = locationMapper.selectCount(new LambdaQueryWrapper<Location>()
                .eq(Location::getWarehouseId, scoped)
                .eq(Location::getCode, location.getCode())
                .ne(location.getId() != null, Location::getId, location.getId()));
        if (dup > 0) {
            throw new BizException("同一仓库下库位编码不能重复");
        }
        boolean create = location.getId() == null;
        if (create) {
            locationMapper.insert(location);
        } else {
            locationMapper.updateById(location);
        }
        operationLogService.record("系统", create ? "新增库位" : "编辑库位",
                location.getCode() + "（" + location.getZone() + " 区）", scoped);
    }

    public void deleteLocation(Long id) {
        Location location = locationMapper.selectById(id);
        if (location == null) {
            throw new BizException("库位不存在");
        }
        if (!AuthContext.isAdmin() && !AuthContext.warehouseId().equals(location.getWarehouseId())) {
            throw new BizException("无权删除其他仓库的库位");
        }
        Long used = inventoryMapper.selectCount(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getLocationId, id));
        if (used > 0) {
            throw new BizException("该库位仍有库存，不能删除");
        }
        Long referenced = inboundItemMapper.selectCount(new LambdaQueryWrapper<InboundItem>()
                .eq(InboundItem::getLocationId, id))
                + outboundItemMapper.selectCount(new LambdaQueryWrapper<OutboundItem>()
                .eq(OutboundItem::getLocationId, id));
        if (referenced > 0) {
            throw new BizException("该库位已被历史单据引用，不能删除");
        }
        Long stocktakes = stocktakeMapper.selectCount(new LambdaQueryWrapper<Stocktake>()
                .eq(Stocktake::getLocationId, id));
        if (stocktakes > 0) {
            throw new BizException("该库位存在盘点历史记录，不能删除，可改为停用");
        }
        locationMapper.deleteById(id);
        operationLogService.record("系统", "删除库位", location.getCode(), location.getWarehouseId());
    }
}
