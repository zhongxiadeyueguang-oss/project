package com.wms.service;

import com.wms.common.AuthContext;
import com.wms.mapper.DashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    private final DashboardMapper dashboardMapper;
    private final RoleService roleService;

    public Map<String, Object> overview(Long warehouseId) {
        Long scope = AuthContext.scope(warehouseId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overview", dashboardMapper.selectOverview(scope));
        data.put("categories", dashboardMapper.selectCategoryStock(scope));
        data.put("lowStock", dashboardMapper.selectLowStock(scope));
        // 出库/入库明细按权限返回，避免只读角色看到无权访问的业务单据
        String role = AuthContext.get() == null ? null : AuthContext.get().role();
        if (roleService.has(role, "outbound:view")) {
            data.put("recentOutbound", dashboardMapper.selectRecentOutbound(scope));
        }
        if (roleService.has(role, "inbound:view")) {
            data.put("recentInbound", dashboardMapper.selectRecentInbound(scope));
        }
        data.put("zoneStock", dashboardMapper.selectZoneStock(scope));
        return data;
    }

    /**
     * 最近 7 天出入库趋势，缺失日期补 0
     */
    public Map<String, Object> trend(Long warehouseId) {
        Long scope = AuthContext.scope(warehouseId);
        Map<String, Long> inbound = toDayMap(dashboardMapper.selectInboundTrend(scope));
        Map<String, Long> outbound = toDayMap(dashboardMapper.selectOutboundTrend(scope));
        List<String> days = new ArrayList<>();
        List<Long> inData = new ArrayList<>();
        List<Long> outData = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String key = date.toString();
            days.add(date.format(DAY));
            inData.add(inbound.getOrDefault(key, 0L));
            outData.add(outbound.getOrDefault(key, 0L));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", days);
        result.put("inbound", inData);
        result.put("outbound", outData);
        return result;
    }

    private Map<String, Long> toDayMap(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            map.put(String.valueOf(row.get("d")), ((Number) row.get("c")).longValue());
        }
        return map;
    }
}
