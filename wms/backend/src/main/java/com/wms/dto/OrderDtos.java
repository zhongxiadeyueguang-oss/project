package com.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class OrderDtos {

    public record InboundItemReq(
            @NotNull(message = "商品不能为空") Long skuId,
            @NotNull(message = "库位不能为空") Long locationId,
            @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量必须大于 0") Integer qty,
            String batchNo,
            LocalDate productionDate,
            LocalDate expireDate) {
    }

    public record InboundCreateReq(
            Long warehouseId,
            @NotNull(message = "供应商不能为空") Long supplierId,
            String type,
            String remark,
            @Valid @NotEmpty(message = "请添加入库明细") List<InboundItemReq> items) {
    }

    public record OutboundItemReq(
            @NotNull(message = "商品不能为空") Long skuId,
            @NotNull(message = "库位不能为空") Long locationId,
            @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量必须大于 0") Integer qty) {
    }

    public record OutboundCreateReq(
            Long warehouseId,
            @NotBlank(message = "客户不能为空") String customer,
            String remark,
            @Valid @NotEmpty(message = "请添加出库明细") List<OutboundItemReq> items) {
    }

    public record WaveAssignReq(
            @NotEmpty(message = "请选择出库单") List<Long> orderIds,
            @NotNull(message = "请指定拣货员") Long pickerId) {
    }

    public record WaveReassignReq(
            @NotNull(message = "请指定拣货员") Long pickerId) {
    }

    public record BatchCancelReq(
            @NotEmpty(message = "请选择要取消的出库单") List<Long> ids) {
    }

    public record PickItemReq(
            @NotNull(message = "明细不能为空") Long itemId,
            @NotNull(message = "拣货数量不能为空") @Min(value = 0, message = "拣货数量不合法") Integer pickedQty) {
    }

    public record PickReq(
            @NotNull(message = "波次不能为空") Long waveId,
            @Valid @NotEmpty(message = "请填写拣货结果") List<PickItemReq> items) {
    }
}
