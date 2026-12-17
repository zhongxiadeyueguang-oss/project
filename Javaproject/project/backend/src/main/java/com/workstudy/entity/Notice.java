package com.workstudy.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notice")
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Long publisherId;

    @Column(length = 50)
    private String publisherName;

    @Column(length = 20)
    private String type = "ANNOUNCEMENT";

    private LocalDateTime createdAt = LocalDateTime.now();
}
