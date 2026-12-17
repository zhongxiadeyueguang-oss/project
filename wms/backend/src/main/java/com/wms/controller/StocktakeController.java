package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.dto.StocktakeDtos.CreateReq;
import com.wms.dto.StocktakeDtos.SubmitReq;
import com.wms.service.StocktakeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/stocktake")
@RequiredArgsConstructor
public class StocktakeController {

    private final StocktakeService stocktakeService;

    @GetMapping
    @RequirePerm("stocktake:view")
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) Long warehouseId) {
        return Result.ok(stocktakeService.page(page, size, kw, status, warehouseId));
    }

    @GetMapping("/plans/{planNo}")
    @RequirePerm("stocktake:view")
    public Result<java.util.List<Map<String, Object>>> planDetail(@PathVariable String planNo) {
        return Result.ok(stocktakeService.planDetail(planNo));
    }

    @PostMapping("/plans")
    @RequirePerm("stocktake:write")
    public Result<Integer> create(@Valid @RequestBody CreateReq req) {
        return Result.ok(stocktakeService.create(req));
    }

    @PostMapping("/submit")
    @RequirePerm("stocktake:write")
    public Result<Integer> submit(@Valid @RequestBody SubmitReq req) {
        return Result.ok(stocktakeService.submit(req));
    }

    @PostMapping("/plans/{planNo}/cancel")
    @RequirePerm("stocktake:write")
    public Result<Integer> cancelPlan(@PathVariable String planNo) {
        return Result.ok(stocktakeService.cancelPlan(planNo));
    }
}
