package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.SalaryGenerateRequest;
import com.workstudy.entity.SalaryRecord;
import com.workstudy.service.SalaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/salary")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    @GetMapping("/mine")
    public ApiResponse<Map<String, Object>> mine() {
        return ApiResponse.ok(salaryService.mine());
    }

    @GetMapping("/job/{jobId}")
    public ApiResponse<Map<String, Object>> jobSalary(@PathVariable Long jobId) {
        return ApiResponse.ok(salaryService.jobSalary(jobId));
    }

    @PostMapping("/job/{jobId}/generate")
    public ApiResponse<Map<String, Object>> generate(@PathVariable Long jobId,
                                                     @Valid @RequestBody SalaryGenerateRequest request) {
        return ApiResponse.ok("薪资记录已生成", salaryService.generate(jobId, request.getPeriod()));
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<SalaryRecord> pay(@PathVariable Long id) {
        return ApiResponse.ok("薪资已标记为已发放", salaryService.pay(id));
    }
}
