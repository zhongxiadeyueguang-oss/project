package com.wms.dto;

import jakarta.validation.constraints.NotBlank;

public record UserSaveReq(
        @NotBlank(message = "账号不能为空") String username,
        String password,
        String realName,
        String role,
        Long warehouseId,
        Integer status) {
}
