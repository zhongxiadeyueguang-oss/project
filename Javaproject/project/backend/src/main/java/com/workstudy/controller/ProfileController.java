package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.PasswordRequest;
import com.workstudy.dto.ProfileUpdateRequest;
import com.workstudy.dto.VerifyRequest;
import com.workstudy.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ApiResponse<Map<String, Object>> get() {
        return ApiResponse.ok(profileService.get());
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> update(@RequestBody ProfileUpdateRequest request) {
        return ApiResponse.ok("资料已保存", profileService.update(request));
    }

    @PostMapping("/verify")
    public ApiResponse<Map<String, Object>> verify(@Valid @RequestBody VerifyRequest request) {
        return ApiResponse.ok("实名认证成功", profileService.verify(request));
    }

    @PutMapping("/password")
    public ApiResponse<Map<String, Object>> changePassword(@Valid @RequestBody PasswordRequest request) {
        return ApiResponse.ok("密码修改成功", profileService.changePassword(request));
    }
}
