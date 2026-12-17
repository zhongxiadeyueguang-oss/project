package com.workstudy.repository;

import com.workstudy.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {

    List<SalaryRecord> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<SalaryRecord> findByJobIdOrderByCreatedAtDesc(Long jobId);

    List<SalaryRecord> findByJobId(Long jobId);

    Optional<SalaryRecord> findByApplicationIdAndPeriod(Long applicationId, String period);

    List<SalaryRecord> findByApplicationId(Long applicationId);
}
