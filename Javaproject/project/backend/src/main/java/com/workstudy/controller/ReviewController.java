package com.workstudy.controller;

import com.workstudy.common.ApiResponse;
import com.workstudy.dto.ReviewRequest;
import com.workstudy.entity.Review;
import com.workstudy.service.ReviewService;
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
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/pending")
    public ApiResponse<Map<String, Object>> pending() {
        return ApiResponse.ok(reviewService.pending());
    }

    @PostMapping
    public ApiResponse<Review> create(@Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok("评价已提交", reviewService.create(request));
    }

    @GetMapping("/mine")
    public ApiResponse<Map<String, Object>> mine() {
        return ApiResponse.ok(reviewService.mine());
    }

    @GetMapping("/job/{jobId}")
    public ApiResponse<Map<String, Object>> jobReviews(@PathVariable Long jobId) {
        return ApiResponse.ok(reviewService.jobReviews(jobId));
    }
}
