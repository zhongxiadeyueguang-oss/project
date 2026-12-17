package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "student_profile")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(length = 30)
    private String studentNo;

    @Column(length = 50)
    private String major;

    @Column(length = 20)
    private String grade;

    @Column(length = 50)
    private String college;

    @Column(length = 500)
    private String skills;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private Boolean verified = false;

    @Column(length = 30)
    private String idCardMasked;
}
