package com.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("wms_outbound_item")
public class OutboundItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long skuId;
    private Long locationId;
    private Integer qty;
    private Integer pickedQty;
    /**
     * 下单时的商品价格快照，出库结算以此为准
     */
    private BigDecimal price;
}
