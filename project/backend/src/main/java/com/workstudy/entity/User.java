package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_user", uniqueConstraints = @UniqueConstraint(name = "uk_user_username", columnNames = "username"))
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(length = 50)
    private String realName;

    @Column(length = 30)
    private String phone;

    @Column(length = 255)
    private String avatar;

    @Column(nullable = false)
    private Integer status = 1;

    private Integer creditScore = 100;

    private LocalDateTime createdAt = LocalDateTime.now();
}
