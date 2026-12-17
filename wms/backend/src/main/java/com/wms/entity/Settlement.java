package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_settlement")
public class Settlement {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String bizNo;
    private String bizType;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}
