package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_sku")
public class Sku {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String skuCode;
    private String goodsName;
    private String category;
    private String spec;
    private String unit;
    private BigDecimal price;
    private Integer safeStock;
    private Integer status;
    private LocalDateTime createdAt;
}
