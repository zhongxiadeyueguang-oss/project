package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "salary_record")
public class SalaryRecord {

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

    @Transient
    private String studentName;

    @Column(nullable = false)
    private Long employerId;

    @Column(length = 7)
    private String period;

    @Column(precision = 8, scale = 1)
    private BigDecimal hours;

    @Column(precision = 10, scale = 2)
    private BigDecimal rate;

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    private LocalDateTime paidAt;

    private LocalDateTime createdAt = LocalDateTime.now();
}
