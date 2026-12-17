package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Column(nullable = false)
    private Long jobId;

    @Transient
    private String jobTitle;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long employerId;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private Integer durationMinutes;

    @Column(nullable = false, length = 20)
    private String status = "CHECKED_IN";

    @Column(length = 255)
    private String note;

    @Transient
    private String studentName;
}
