package com.workstudy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "申请记录不能为空")
    private Long applicationId;

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分范围为 1 到 5 星")
    @Max(value = 5, message = "评分范围为 1 到 5 星")
    private Integer rating;

    private String content;
}
