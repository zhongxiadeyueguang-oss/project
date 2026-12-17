package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 角色与权限的关联
 */
@Data
@TableName("wms_role_permission")
public class RolePermission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String roleCode;
    private String perm;
}
