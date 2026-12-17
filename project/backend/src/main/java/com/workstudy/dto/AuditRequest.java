package com.workstudy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditRequest {

    @NotNull(message = "请选择审核结果")
    private Boolean approve;

    private String reason;
}
