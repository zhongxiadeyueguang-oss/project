package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.entity.Location;
import com.wms.entity.Sku;
import com.wms.mapper.InventoryBatchMapper;
import com.wms.mapper.InventoryMapper;
import com.wms.mapper.LocationMapper;
import com.wms.mapper.SkuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryBatchMapper batchMapper;
    private final LocationMapper locationMapper;
    private final SkuMapper skuMapper;

    /**
     * 超级管理员可按传入仓库筛选（不传则全部仓库），其他角色固定本仓
     */
    private Long scope(Long warehouseId) {
        return AuthContext.isAdmin() ? warehouseId : AuthContext.warehouseId();
    }

    public IPage<Map<String, Object>> page(long page, long size, String kw, Long warehouseId, String category, Boolean warning) {
        return inventoryMapper.selectInventoryPage(new Page<>(page, size), kw, scope(warehouseId), category, warning);
    }

    public List<Map<String, Object>> batches(Long skuId, Long locationId) {
        return batchMapper.selectBatchList(skuId, locationId, scope(null));
    }

    public long warningSkuCount(Long warehouseId) {
        return inventoryMapper.selectWarningSkuCount(scope(warehouseId));
    }

    public List<Map<String, Object>> locationMap(Long warehouseId, String zone) {
        // 管理员不传仓库时返回全部仓库库位，由前端按仓库分组展示
        Long scoped = AuthContext.isAdmin() ? warehouseId : AuthContext.warehouseId();
        return locationMapper.selectLocationMap(scoped, zone);
    }

    public List<Map<String, Object>> locationStock(Long locationId) {
        Location location = locationMapper.selectById(locationId);
        if (location == null || !AuthContext.canAccess(location.getWarehouseId())) {
            throw new BizException("库位不存在或不属于当前账号可访问的仓库");
        }
        return locationMapper.selectLocationStock(locationId);
    }

    public List<String> categories() {
        return skuMapper.selectObjs(new QueryWrapper<Sku>().select("DISTINCT category"))
                .stream().map(String::valueOf).sorted().collect(Collectors.toList());
    }

    public Map<String, Object> summary(Long warehouseId) {
        return inventoryMapper.selectSummary(scope(warehouseId));
    }
}
