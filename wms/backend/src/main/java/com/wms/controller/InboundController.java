package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.dto.OrderDtos.InboundCreateReq;
import com.wms.service.InboundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/inbound")
@RequiredArgsConstructor
public class InboundController {

    private final InboundService inboundService;

    @GetMapping("/orders")
    @RequirePerm("inbound:view")
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String type,
                                                   @RequestParam(required = false) Long warehouseId) {
        return Result.ok(inboundService.page(page, size, kw, status, type, warehouseId));
    }

    @GetMapping("/orders/{id}")
    @RequirePerm("inbound:view")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(inboundService.detail(id));
    }

    @PostMapping("/orders")
    @RequirePerm("inbound:create")
    public Result<Long> create(@Valid @RequestBody InboundCreateReq req) {
        return Result.ok(inboundService.create(req));
    }

    @PostMapping("/orders/{id}/confirm")
    @RequirePerm("inbound:confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        inboundService.confirm(id);
        return Result.ok();
    }

    @PostMapping("/orders/{id}/cancel")
    @RequirePerm("inbound:cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        inboundService.cancel(id);
        return Result.ok();
    }
}
