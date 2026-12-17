package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wms_wave")
public class Wave {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String waveNo;
    private Long warehouseId;
    private String status;
    private String picker;
    /**
     * 指派拣货员账号 ID；为空表示未指派
     */
    private Long pickerId;
    private Integer orderCount;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
}
