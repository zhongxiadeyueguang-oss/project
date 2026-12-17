package com.workstudy.repository;

import com.workstudy.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByReviewerIdOrderByCreatedAtDesc(Long reviewerId);

    List<Review> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);

    List<Review> findByJobIdOrderByCreatedAtDesc(Long jobId);

    boolean existsByApplicationIdAndReviewerId(Long applicationId, Long reviewerId);
}
