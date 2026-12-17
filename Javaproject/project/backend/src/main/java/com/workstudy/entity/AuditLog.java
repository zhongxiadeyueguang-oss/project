package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long jobId;

    @Column(length = 120)
    private String objectTitle;

    private Long operatorId;

    @Column(length = 50)
    private String operatorName;

    @Column(length = 20)
    private String action;

    @Column(length = 255)
    private String reason;

    private LocalDateTime createdAt = LocalDateTime.now();
}
