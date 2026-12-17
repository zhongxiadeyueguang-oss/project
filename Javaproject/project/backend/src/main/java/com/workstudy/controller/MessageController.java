package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public ApiResponse<Map<String, Object>> list() {
        return ApiResponse.ok(messageService.list());
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> read(@PathVariable Long id) {
        messageService.read(id);
        return ApiResponse.ok("已读", null);
    }

    @PostMapping("/read-all")
    public ApiResponse<Map<String, Object>> readAll() {
        return ApiResponse.ok("全部消息已读", messageService.readAll());
    }
}
