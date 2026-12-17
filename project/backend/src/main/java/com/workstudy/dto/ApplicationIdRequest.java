package com.workstudy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationIdRequest {

    @NotNull(message = "申请记录不能为空")
    private Long applicationId;
}
