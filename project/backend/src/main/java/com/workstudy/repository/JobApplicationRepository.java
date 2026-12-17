package com.workstudy.repository;

import com.workstudy.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<JobApplication> findByJobIdOrderByCreatedAtDesc(Long jobId);

    List<JobApplication> findByStudentIdAndStatusIn(Long studentId, List<String> statuses);

    List<JobApplication> findByEmployerIdAndStatusIn(Long employerId, List<String> statuses);

    long countByJobId(Long jobId);

    long countByJobIdAndStatus(Long jobId, String status);

    long countByStatus(String status);

    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
}
