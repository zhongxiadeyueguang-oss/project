package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.JobRequest;
import com.workstudy.entity.Job;
import com.workstudy.service.JobService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(defaultValue = "") String keyword,
                                                 @RequestParam(defaultValue = "") String category,
                                                 @RequestParam(defaultValue = "") String salaryType,
                                                 @RequestParam(defaultValue = "latest") String sort,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(jobService.list(keyword, category, salaryType, sort, page, size));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.ok(jobService.stats());
    }

    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> categories() {
        return ApiResponse.ok(jobService.categories());
    }

    @GetMapping("/mine")
    public ApiResponse<Map<String, Object>> mine() {
        return ApiResponse.ok(jobService.mine());
    }

    @GetMapping("/{id}")
    public ApiResponse<Job> detail(@PathVariable Long id) {
        return ApiResponse.ok(jobService.detail(id));
    }

    @PostMapping
    public ApiResponse<Job> publish(@Valid @RequestBody JobRequest request) {
        return ApiResponse.ok("岗位已提交，等待管理员审核", jobService.publish(request));
    }

    @PostMapping("/{id}/close")
    public ApiResponse<Void> close(@PathVariable Long id) {
        jobService.close(id);
        return ApiResponse.ok("岗位已关闭", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Job> update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return ApiResponse.ok("岗位已更新，等待管理员重新审核", jobService.update(id, request));
    }
}
