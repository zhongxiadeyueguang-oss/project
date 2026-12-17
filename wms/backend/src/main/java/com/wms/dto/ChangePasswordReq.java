package com.wms.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordReq(
        @NotBlank(message = "请输入原密码") String oldPassword,
        @NotBlank(message = "请输入新密码") String newPassword) {
}
