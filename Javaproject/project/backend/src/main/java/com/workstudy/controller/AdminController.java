package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.AuditRequest;
import com.workstudy.dto.StatusRequest;
import com.workstudy.entity.Job;
import com.workstudy.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(adminService.dashboard());
    }

    @GetMapping("/users")
    public ApiResponse<Map<String, Object>> users(@RequestParam(defaultValue = "") String role,
                                                  @RequestParam(defaultValue = "") String keyword,
                                                  @RequestParam(defaultValue = "") String college,
                                                  @RequestParam(defaultValue = "-1") int status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminService.users(role, keyword, college, status, page, size));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Map<String, Object>> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody StatusRequest request) {
        return ApiResponse.ok("账号状态已更新", adminService.updateUserStatus(id, request.getStatus()));
    }

    @GetMapping("/jobs")
    public ApiResponse<Map<String, Object>> jobs(@RequestParam(defaultValue = "") String status,
                                                 @RequestParam(defaultValue = "") String keyword,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminService.jobs(status, keyword, page, size));
    }

    @PostMapping("/jobs/{id}/audit")
    public ApiResponse<Job> audit(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        return ApiResponse.ok("审核已完成", adminService.audit(id, request));
    }

    @GetMapping("/logs")
    public ApiResponse<Map<String, Object>> logs(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminService.logs(page, size));
    }
}
