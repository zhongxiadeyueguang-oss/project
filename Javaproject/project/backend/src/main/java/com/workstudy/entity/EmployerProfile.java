package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "employer_profile")
public class EmployerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(length = 100)
    private String companyName;

    @Column(length = 50)
    private String contact;

    @Column(length = 30)
    private String phone;

    @Column(length = 200)
    private String address;

    @Column(length = 100)
    private String licenseNo;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean verified = false;
}
