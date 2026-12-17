package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志：记录关键业务动作，供管理员审计
 */
@Data
@TableName("wms_operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long warehouseId;
    private String module;
    private String action;
    private String detail;
    private String ip;
    private LocalDateTime createdAt;
}
