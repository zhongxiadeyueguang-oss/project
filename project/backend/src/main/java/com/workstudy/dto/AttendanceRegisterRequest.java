package com.workstudy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttendanceRegisterRequest {

    @NotNull(message = "请选择录用记录")
    private Long applicationId;

    @NotBlank(message = "请选择考勤日期")
    private String workDate;

    @NotBlank(message = "请填写开始时间")
    private String startTime;

    @NotBlank(message = "请填写结束时间")
    private String endTime;

    private String note;
}
