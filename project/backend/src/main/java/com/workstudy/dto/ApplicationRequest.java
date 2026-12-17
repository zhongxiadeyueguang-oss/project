package com.workstudy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationRequest {

    @NotNull(message = "请选择要申请的岗位")
    private Long jobId;

    private String coverLetter;
}
