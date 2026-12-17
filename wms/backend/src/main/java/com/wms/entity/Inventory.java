package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wms_inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long skuId;
    private Long locationId;
    private Integer qty;
    private Integer lockedQty;
    /** 乐观锁版本号：配合 OptimisticLockerInnerInterceptor，updateById 时自动带 version 条件 */
    @Version
    private Integer version;
    private LocalDateTime updatedAt;
}
