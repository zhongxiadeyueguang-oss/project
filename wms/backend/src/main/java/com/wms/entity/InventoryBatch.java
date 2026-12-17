package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("wms_inventory_batch")
public class InventoryBatch {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long skuId;
    private Long locationId;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expireDate;
    private Integer qty;
    private LocalDateTime createdAt;
}
