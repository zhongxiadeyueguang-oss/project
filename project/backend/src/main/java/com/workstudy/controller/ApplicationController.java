package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.ApplicationRequest;
import com.workstudy.dto.ReplyRequest;
import com.workstudy.entity.JobApplication;
import com.workstudy.service.ApplicationService;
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
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ApiResponse<JobApplication> apply(@Valid @RequestBody ApplicationRequest request) {
        return ApiResponse.ok("申请已提交", applicationService.apply(request));
    }

    @GetMapping("/mine")
    public ApiResponse<Map<String, Object>> mine() {
        return ApiResponse.ok(applicationService.mine());
    }

    @GetMapping("/job/{jobId}")
    public ApiResponse<Map<String, Object>> jobApplications(@PathVariable Long jobId) {
        return ApiResponse.ok(applicationService.jobApplications(jobId));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<JobApplication> approve(@PathVariable Long id) {
        return ApiResponse.ok("已通过初审", applicationService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<JobApplication> reject(@PathVariable Long id,
                                              @RequestBody(required = false) ReplyRequest request) {
        String reply = request == null ? null : request.getReply();
        return ApiResponse.ok("已拒绝该申请", applicationService.reject(id, reply));
    }

    @PostMapping("/{id}/hire")
    public ApiResponse<JobApplication> hire(@PathVariable Long id) {
        return ApiResponse.ok("已录用该学生", applicationService.hire(id));
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<JobApplication> complete(@PathVariable Long id) {
        return ApiResponse.ok("用工已结束", applicationService.complete(id));
    }

    @PostMapping("/{id}/resign")
    public ApiResponse<JobApplication> resign(@PathVariable Long id) {
        return ApiResponse.ok("已提交辞职", applicationService.resign(id));
    }

    @PostMapping("/{id}/withdraw")
    public ApiResponse<JobApplication> withdraw(@PathVariable Long id) {
        return ApiResponse.ok("申请已撤回", applicationService.withdraw(id));
    }
}
