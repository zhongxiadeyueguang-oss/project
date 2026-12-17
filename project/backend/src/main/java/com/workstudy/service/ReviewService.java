package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.ReviewRequest;
import com.workstudy.entity.Job;
import com.workstudy.entity.JobApplication;
import com.workstudy.entity.Review;
import com.workstudy.entity.User;
import com.workstudy.repository.JobApplicationRepository;
import com.workstudy.repository.JobRepository;
import com.workstudy.repository.ReviewRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final EmployerNameService employerNameService;

    public Map<String, Object> pending() {
        String role = UserContext.requireRole();
        Long userId = UserContext.requireUserId();
        List<JobApplication> applications;
        if ("STUDENT".equals(role)) {
            applications = applicationRepository.findByStudentIdAndStatusIn(userId, List.of("COMPLETED", "RESIGNED"));
        } else if ("EMPLOYER".equals(role)) {
            applications = applicationRepository.findByEmployerIdAndStatusIn(userId, List.of("COMPLETED", "RESIGNED"));
        } else {
            return PageSupport.result(new ArrayList<>());
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (JobApplication application : applications) {
            if (reviewRepository.existsByApplicationIdAndReviewerId(application.getId(), userId)) {
                continue;
            }
            Job job = jobRepository.findById(application.getJobId()).orElse(null);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("applicationId", application.getId());
            item.put("jobId", application.getJobId());
            item.put("jobTitle", job == null ? null : job.getTitle());
            item.put("status", application.getStatus());
            item.put("createdAt", application.getCreatedAt());
            if ("STUDENT".equals(role)) {
                item.put("revieweeId", application.getEmployerId());
                item.put("targetName", employerNameService.resolve(application.getEmployerId()));
            } else {
                item.put("revieweeId", application.getStudentId());
                item.put("targetName", userRepository.findById(application.getStudentId())
                        .map(User::getRealName).orElse("学生用户"));
            }
            list.add(item);
        }
        return PageSupport.result(list);
    }

    @Transactional
    public Review create(ReviewRequest request) {
        String role = UserContext.requireRole();
        Long userId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        boolean isStudent = "STUDENT".equals(role) && application.getStudentId().equals(userId);
        boolean isEmployer = "EMPLOYER".equals(role) && application.getEmployerId().equals(userId);
        if (!isStudent && !isEmployer) {
            throw new BusinessException("无权评价该申请");
        }
        if (!"COMPLETED".equals(application.getStatus()) && !"RESIGNED".equals(application.getStatus())) {
            throw new BusinessException("工作结束或学生辞职后方可评价");
        }
        if (reviewRepository.existsByApplicationIdAndReviewerId(application.getId(), userId)) {
            throw new BusinessException("你已评价过该申请");
        }
        Review review = new Review();
        review.setApplicationId(application.getId());
        review.setJobId(application.getJobId());
        review.setReviewerId(userId);
        review.setReviewerRole(role);
        if (isStudent) {
            review.setRevieweeId(application.getEmployerId());
        } else {
            review.setRevieweeId(application.getStudentId());
        }
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setCreatedAt(LocalDateTime.now());
        Review saved = reviewRepository.save(review);
        fillDisplay(saved);
        return saved;
    }

    public Map<String, Object> mine() {
        Long userId = UserContext.requireUserId();
        List<Review> sent = reviewRepository.findByReviewerIdOrderByCreatedAtDesc(userId);
        List<Review> received = reviewRepository.findByRevieweeIdOrderByCreatedAtDesc(userId);
        List<Review> all = new ArrayList<>(sent);
        all.addAll(received);
        all.forEach(this::fillDisplay);
        all.sort(Comparator.comparing(Review::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        Map<String, Object> data = PageSupport.result(all);
        data.put("sent", sent);
        data.put("received", received);
        return data;
    }

    public Map<String, Object> jobReviews(Long jobId) {
        String role = UserContext.requireRole();
        Long userId = UserContext.requireUserId();
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!"EMPLOYER".equals(role) || !job.getEmployerId().equals(userId)) {
            throw new BusinessException("无权查看该岗位的评价");
        }
        List<Review> list = reviewRepository.findByJobIdOrderByCreatedAtDesc(jobId);
        list.forEach(this::fillDisplay);
        return PageSupport.result(list);
    }

    private void fillDisplay(Review review) {
        review.setJobTitle(jobRepository.findById(review.getJobId())
                .map(Job::getTitle).orElse(null));
        User reviewee = userRepository.findById(review.getRevieweeId()).orElse(null);
        if (reviewee == null) {
            review.setTargetName("用户");
        } else if ("EMPLOYER".equals(reviewee.getRole())) {
            review.setTargetName(employerNameService.resolve(reviewee.getId()));
        } else {
            review.setTargetName(reviewee.getRealName());
        }
    }
}
