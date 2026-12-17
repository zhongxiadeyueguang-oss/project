package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SalaryGenerateRequest {

    @NotBlank(message = "请选择结算月份")
    private String period;
}
