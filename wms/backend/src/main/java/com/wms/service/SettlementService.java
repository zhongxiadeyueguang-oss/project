package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.entity.OutboundOrder;
import com.wms.entity.Settlement;
import com.wms.mapper.OutboundOrderMapper;
import com.wms.mapper.SettlementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementMapper settlementMapper;
    private final OutboundOrderMapper outboundOrderMapper;
    private final OperationLogService operationLogService;

    public IPage<Map<String, Object>> page(long page, long size, String kw, String status, Long warehouseId) {
        return settlementMapper.selectPage(new Page<>(page, size), kw, status, AuthContext.scope(warehouseId));
    }

    public Map<String, Object> summary(Long warehouseId) {
        return settlementMapper.selectSummary(AuthContext.scope(warehouseId));
    }

    public void settle(Long id) {
        Settlement settlement = settlementMapper.selectById(id);
        if (settlement == null) {
            throw new BizException("结算单不存在");
        }
        OutboundOrder order = outboundOrderMapper.selectOne(new LambdaQueryWrapper<OutboundOrder>()
                .eq(OutboundOrder::getOrderNo, settlement.getBizNo()));
        if (order == null || !AuthContext.canAccess(order.getWarehouseId())) {
            throw new BizException("无权操作其他仓库的结算单");
        }
        if (!"待结算".equals(settlement.getStatus())) {
            throw new BizException("该结算单已结算");
        }
        settlement.setStatus("已结算");
        settlementMapper.updateById(settlement);
        operationLogService.record("结算", "确认结算",
                "业务单号 " + settlement.getBizNo() + "，金额 ¥" + settlement.getAmount(), order.getWarehouseId());
    }
}
