package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "message")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long receiverId;

    private Long senderId;

    @Column(length = 150)
    private String title;

    @Column(length = 2000)
    private String content;

    @Column(length = 20)
    private String type = "SYSTEM";

    @Column(nullable = false)
    private Boolean readFlag = false;

    private LocalDateTime createdAt = LocalDateTime.now();
}
