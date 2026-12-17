package com.workstudy.repository;

import com.workstudy.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudentIdOrderByCheckInTimeDesc(Long studentId);

    List<Attendance> findByJobIdOrderByCheckInTimeDesc(Long jobId);

    List<Attendance> findByApplicationIdOrderByCheckInTimeDesc(Long applicationId);

    List<Attendance> findByApplicationId(Long applicationId);
}
