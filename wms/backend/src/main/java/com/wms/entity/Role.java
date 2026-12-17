package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色：可动态新增，权限通过 wms_role_permission 配置
 */
@Data
@TableName("wms_role")
public class Role {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer level;
    private Integer builtin;
    private Integer status;
    private LocalDateTime createdAt;
}
