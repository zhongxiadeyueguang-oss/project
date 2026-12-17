package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.RequirePerm;
import com.wms.common.Result;
import com.wms.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@RequirePerm("audit:view")
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping
    public Result<IPage<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw,
                                                   @RequestParam(required = false) String module,
                                                   @RequestParam(required = false) Long warehouseId) {
        return Result.ok(operationLogService.page(page, size, kw, module, warehouseId));
    }
}
