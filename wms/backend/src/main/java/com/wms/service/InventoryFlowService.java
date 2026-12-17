package com.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.entity.InventoryFlow;
import com.wms.mapper.InventoryFlowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryFlowService {

    private final InventoryFlowMapper flowMapper;

    /**
     * 写入库存流水；before/after 由调用方在更新库存时计算
     */
    public void record(Long warehouseId, Long skuId, Long locationId, String bizType, String bizNo,
                       int changeQty, int beforeQty, int afterQty, String batchNo, String remark) {
        InventoryFlow flow = new InventoryFlow();
        flow.setWarehouseId(warehouseId);
        flow.setSkuId(skuId);
        flow.setLocationId(locationId);
        flow.setBizType(bizType);
        flow.setBizNo(bizNo);
        flow.setChangeQty(changeQty);
        flow.setBeforeQty(beforeQty);
        flow.setAfterQty(afterQty);
        flow.setBatchNo(batchNo);
        flow.setRemark(remark);
        flow.setCreatedAt(LocalDateTime.now());
        flowMapper.insert(flow);
    }

    public IPage<Map<String, Object>> page(long page, long size, Long warehouseId, Long skuId,
                                           Long locationId, String bizType, LocalDateTime start,
                                           LocalDateTime end, String kw) {
        return flowMapper.selectFlowPage(new Page<>(page, size), AuthContext.scope(warehouseId),
                skuId, locationId, bizType, start, end, kw);
    }
}
