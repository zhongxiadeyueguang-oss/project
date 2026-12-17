package com.wms.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record RoleSaveReq(
        Long id,
        String code,
        @NotBlank(message = "角色名称不能为空") String name,
        String description,
        Integer level,
        Integer status,
        List<String> permissions) {
}
