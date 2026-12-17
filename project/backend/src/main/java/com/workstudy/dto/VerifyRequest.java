package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyRequest {

    @NotBlank(message = "请输入学号")
    private String studentNo;

    @NotBlank(message = "请输入身份证号")
    private String idCard;
}
