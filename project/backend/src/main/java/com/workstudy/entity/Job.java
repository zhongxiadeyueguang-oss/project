package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "job")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long employerId;

    @Transient
    private String employerName;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 30)
    private String category;

    @Column(length = 20)
    private String salaryType;

    @Column(precision = 10, scale = 2)
    private BigDecimal salaryAmount;

    @Column(length = 10)
    private String salaryUnit;

    @Column(length = 100)
    private String workTime;

    @Column(length = 120)
    private String location;

    private Integer headcount;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    private Boolean urgent = false;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(length = 255)
    private String rejectReason;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime auditTime;

    @Transient
    private Boolean applied;

    @Transient
    private Integer remaining;

    @Transient
    private Integer applicationCount;

    @Transient
    private Integer hiredCount;

    @Transient
    private String employerDescription;
}
