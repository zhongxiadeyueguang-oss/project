package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.RequirePerm;
import com.wms.common.Result;
import com.wms.service.InventoryFlowService;
import com.wms.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryFlowService inventoryFlowService;

    @GetMapping
    @RequirePerm("inventory:view")
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) Long warehouseId,
                                                   @RequestParam(required = false) String category,
                                                   @RequestParam(required = false) Boolean warning) {
        return Result.ok(inventoryService.page(page, size, kw, warehouseId, category, warning));
    }

    @GetMapping("/warning")
    @RequirePerm("inventory:view")
    public Result<IPage<Map<String, Object>>> warning(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long size,
                                                      @RequestParam(required = false) Long warehouseId) {
        return Result.ok(inventoryService.page(page, size, null, warehouseId, null, true));
    }

    @GetMapping("/warning-count")
    @RequirePerm({"inventory:view", "dashboard:view"})
    public Result<Long> warningCount(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(inventoryService.warningSkuCount(warehouseId));
    }

    @GetMapping("/batches")
    @RequirePerm("inventory:view")
    public Result<List<Map<String, Object>>> batches(@RequestParam(required = false) Long skuId,
                                                     @RequestParam(required = false) Long locationId) {
        return Result.ok(inventoryService.batches(skuId, locationId));
    }

    @GetMapping("/locations")
    @RequirePerm("location:view")
    public Result<List<Map<String, Object>>> locationMap(@RequestParam(required = false) Long warehouseId,
                                                         @RequestParam(required = false) String zone) {
        return Result.ok(inventoryService.locationMap(warehouseId, zone));
    }

    @GetMapping("/locations/{id}/stock")
    @RequirePerm("location:view")
    public Result<List<Map<String, Object>>> locationStock(@PathVariable Long id) {
        return Result.ok(inventoryService.locationStock(id));
    }

    @GetMapping("/categories")
    @RequirePerm("inventory:view")
    public Result<List<String>> categories() {
        return Result.ok(inventoryService.categories());
    }

    @GetMapping("/summary")
    @RequirePerm("inventory:view")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(inventoryService.summary(warehouseId));
    }

    @GetMapping("/flows")
    @RequirePerm("inventory:view")
    public Result<IPage<Map<String, Object>>> flows(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long skuId,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) String bizType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end,
            @RequestParam(required = false) String kw) {
        return Result.ok(inventoryFlowService.page(page, size, warehouseId, skuId, locationId,
                bizType, start, end, kw));
    }
}
