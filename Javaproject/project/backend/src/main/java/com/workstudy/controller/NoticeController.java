package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.NoticeRequest;
import com.workstudy.entity.Notice;
import com.workstudy.service.NoticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(noticeService.list(page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Notice> detail(@PathVariable Long id) {
        return ApiResponse.ok(noticeService.detail(id));
    }

    @PostMapping
    public ApiResponse<Notice> publish(@Valid @RequestBody NoticeRequest request) {
        return ApiResponse.ok("公告已发布", noticeService.publish(request));
    }
}
