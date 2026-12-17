package com.workstudy.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {

    private String realName;
    private String phone;
    private String major;
    private String grade;
    private String college;
    private String skills;
    private String bio;
    private String companyName;
    private String contact;
    private String address;
    private String description;
}
