package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterEmployerRequest {

    @NotBlank(message = "请输入用户名")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;

    @NotBlank(message = "请输入联系人姓名")
    private String realName;

    private String phone;

    @NotBlank(message = "请输入单位名称")
    private String companyName;

    private String contact;
    private String address;
    private String licenseNo;
    private String description;
}
