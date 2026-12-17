package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterStudentRequest {

    @NotBlank(message = "请输入用户名")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;

    @NotBlank(message = "请输入真实姓名")
    private String realName;

    private String phone;
    private String studentNo;
    private String major;
    private String grade;
    private String college;
}
