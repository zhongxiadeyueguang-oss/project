package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/settlement")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @GetMapping
    @RequirePerm("settlement:view")
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) Long warehouseId) {
        return Result.ok(settlementService.page(page, size, kw, status, warehouseId));
    }

    @GetMapping("/summary")
    @RequirePerm("settlement:view")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(settlementService.summary(warehouseId));
    }

    @PostMapping("/{id}/settle")
    @RequirePerm("settlement:write")
    public Result<Void> settle(@PathVariable Long id) {
        settlementService.settle(id);
        return Result.ok();
    }
}
