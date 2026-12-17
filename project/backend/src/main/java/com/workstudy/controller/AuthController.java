package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.LoginRequest;
import com.workstudy.dto.RegisterEmployerRequest;
import com.workstudy.dto.RegisterStudentRequest;
import com.workstudy.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register/student")
    public ApiResponse<Map<String, Object>> registerStudent(@Valid @RequestBody RegisterStudentRequest request) {
        return ApiResponse.ok(authService.registerStudent(request));
    }

    @PostMapping("/register/employer")
    public ApiResponse<Map<String, Object>> registerEmployer(@Valid @RequestBody RegisterEmployerRequest request) {
        return ApiResponse.ok(authService.registerEmployer(request));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        return ApiResponse.ok(authService.me());
    }
}
