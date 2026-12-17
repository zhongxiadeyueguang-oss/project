package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.dto.OrderDtos.BatchCancelReq;
import com.wms.dto.OrderDtos.OutboundCreateReq;
import com.wms.dto.OrderDtos.PickReq;
import com.wms.dto.OrderDtos.WaveAssignReq;
import com.wms.dto.OrderDtos.WaveReassignReq;
import com.wms.service.OutboundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/outbound")
@RequiredArgsConstructor
public class OutboundController {

    private final OutboundService outboundService;

    @GetMapping("/orders")
    @RequirePerm("outbound:view")
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) Boolean overdue,
                                                   @RequestParam(required = false) Long warehouseId) {
        return Result.ok(outboundService.page(page, size, kw, status, overdue, warehouseId));
    }

    @GetMapping("/orders/{id}")
    @RequirePerm("outbound:view")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(outboundService.detail(id));
    }

    @PostMapping("/orders")
    @RequirePerm("outbound:create")
    public Result<Long> create(@Valid @RequestBody OutboundCreateReq req) {
        return Result.ok(outboundService.create(req));
    }

    @PostMapping("/orders/{id}/cancel")
    @RequirePerm("outbound:cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        outboundService.cancel(id);
        return Result.ok();
    }

    @PostMapping("/orders/{id}/revoke")
    @RequirePerm("warehouse:manage")
    public Result<Void> revoke(@PathVariable Long id) {
        outboundService.revoke(id);
        return Result.ok();
    }

    @PostMapping("/orders/batch-cancel")
    @RequirePerm("outbound:cancel")
    public Result<Integer> batchCancel(@Valid @RequestBody BatchCancelReq req) {
        return Result.ok(outboundService.batchCancel(req.ids()));
    }

    @PostMapping("/orders/{id}/ship")
    @RequirePerm("outbound:ship")
    public Result<Void> ship(@PathVariable Long id) {
        outboundService.ship(id);
        return Result.ok();
    }

    @GetMapping("/customers")
    @RequirePerm("outbound:view")
    public Result<List<String>> customers(@RequestParam(required = false) Long warehouseId) {
        return Result.ok(outboundService.customers(warehouseId));
    }

    @GetMapping("/waves")
    @RequirePerm("outbound:view")
    public Result<IPage<Map<String, Object>>> waves(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) Long warehouseId) {
        return Result.ok(outboundService.waves(page, size, warehouseId));
    }

    @GetMapping("/waves/{id}")
    @RequirePerm("outbound:view")
    public Result<Map<String, Object>> waveDetail(@PathVariable Long id) {
        return Result.ok(outboundService.waveDetail(id));
    }

    @PostMapping("/waves/assign")
    @RequirePerm("wave:assign")
    public Result<Long> assign(@Valid @RequestBody WaveAssignReq req) {
        return Result.ok(outboundService.assignWave(req));
    }

    @PostMapping("/waves/{id}/reassign")
    @RequirePerm("wave:assign")
    public Result<Void> reassign(@PathVariable Long id, @Valid @RequestBody WaveReassignReq req) {
        outboundService.reassignWave(id, req.pickerId());
        return Result.ok();
    }

    @PostMapping("/waves/{id}/cancel")
    @RequirePerm("wave:assign")
    public Result<Void> cancelWave(@PathVariable Long id) {
        outboundService.cancelWave(id);
        return Result.ok();
    }

    @PostMapping("/waves/pick")
    @RequirePerm("wave:pick")
    public Result<Void> pick(@Valid @RequestBody PickReq req) {
        outboundService.pick(req);
        return Result.ok();
    }
}
