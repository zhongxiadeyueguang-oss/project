package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wms_stocktake")
public class Stocktake {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String planNo;
    private Long locationId;
    private Long skuId;
    private Integer systemQty;
    private Integer actualQty;
    private Integer diff;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
}
