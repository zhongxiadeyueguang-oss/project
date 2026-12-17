package com.workstudy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusRequest {

    @NotNull(message = "请选择账号状态")
    private Integer status;
}
