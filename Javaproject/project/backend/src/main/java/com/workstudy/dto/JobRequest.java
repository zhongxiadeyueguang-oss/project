package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class JobRequest {

    @NotBlank(message = "请输入岗位名称")
    private String title;

    private String category;

    private String salaryType;

    @NotNull(message = "请输入薪资数额")
    private BigDecimal salaryAmount;

    private String salaryUnit;
    private String workTime;
    private String location;
    private Integer headcount;
    private String description;
    private String requirements;
    private Boolean urgent;
}
