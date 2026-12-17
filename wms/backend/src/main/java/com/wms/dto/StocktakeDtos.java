package com.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class StocktakeDtos {

    public record CreateReq(@NotNull(message = "请选择库位") Long locationId) {
    }

    public record ItemReq(
            @NotNull(message = "盘点明细不能为空") Long id,
            @NotNull(message = "实盘数量不能为空") @Min(value = 0, message = "实盘数量不能为负") Integer actualQty) {
    }

    public record SubmitReq(
            @NotBlank(message = "盘点计划不能为空") String planNo,
            @Valid @NotEmpty(message = "请填写盘点结果") List<ItemReq> items) {
    }
}
