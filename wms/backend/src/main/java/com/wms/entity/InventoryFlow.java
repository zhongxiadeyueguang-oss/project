package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存流水：记录每一次库存增减的来龙去脉
 */
@Data
@TableName("wms_inventory_flow")
public class InventoryFlow {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warehouseId;
    private Long skuId;
    private Long locationId;
    private String bizType;
    private String bizNo;
    private Integer changeQty;
    private Integer beforeQty;
    private Integer afterQty;
    private String batchNo;
    private String remark;
    private LocalDateTime createdAt;
}
