package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.ApplicationIdRequest;
import com.workstudy.dto.AttendanceRegisterRequest;
import com.workstudy.entity.Attendance;
import com.workstudy.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/checkin")
    public ApiResponse<Attendance> checkIn(@Valid @RequestBody ApplicationIdRequest request) {
        return ApiResponse.ok("签到成功", attendanceService.checkIn(request.getApplicationId()));
    }

    @PostMapping("/checkout")
    public ApiResponse<Attendance> checkOut(@Valid @RequestBody ApplicationIdRequest request) {
        return ApiResponse.ok("签退成功", attendanceService.checkOut(request.getApplicationId()));
    }

    @GetMapping("/mine")
    public ApiResponse<Map<String, Object>> mine() {
        return ApiResponse.ok(attendanceService.mine());
    }

    @PostMapping("/register")
    public ApiResponse<Attendance> register(@Valid @RequestBody AttendanceRegisterRequest request) {
        return ApiResponse.ok("考勤已登记", attendanceService.register(request));
    }

    @GetMapping("/job/{jobId}")
    public ApiResponse<Map<String, Object>> jobRecords(@PathVariable Long jobId) {
        return ApiResponse.ok(attendanceService.jobRecords(jobId));
    }

    @GetMapping("/employments")
    public ApiResponse<List<Map<String, Object>>> employments() {
        return ApiResponse.ok(attendanceService.employments());
    }
}
