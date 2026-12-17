package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "job_application")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long jobId;

    @Transient
    private String jobTitle;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long employerId;

    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(length = 500)
    private String reply;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime handledAt;

    @Transient
    private String employerName;

    @Transient
    private String salaryType;

    @Transient
    private BigDecimal salaryAmount;

    @Transient
    private String salaryUnit;

    @Transient
    private String studentName;

    @Transient
    private String studentNo;

    @Transient
    private String major;

    @Transient
    private String grade;

    @Transient
    private String college;

    @Transient
    private Integer creditScore;

    @Transient
    private String skills;

    @Transient
    private String bio;

    @Transient
    private String phone;

    @Transient
    private Boolean verified;
}
