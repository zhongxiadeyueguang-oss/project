package com.wms.controller;

import com.wms.common.RequirePerm;
import com.wms.common.Result;
import com.wms.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@RequirePerm("dashboard:view")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(dashboardService.overview(warehouseId));
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(dashboardService.trend(warehouseId));
    }
}
