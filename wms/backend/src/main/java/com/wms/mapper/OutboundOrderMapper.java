package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {

    @Select("""
            <script>
            SELECT o.id, o.order_no AS orderNo, o.customer, o.status, o.wave_id AS waveId,
                   o.total_qty AS totalQty, o.amount, o.remark,
                   o.created_at AS createdAt, o.shipped_at AS shippedAt, w.wave_no AS waveNo,
                   o.warehouse_id AS warehouseId, wh.name AS warehouseName,
                   CASE WHEN o.status = '待分配' AND o.created_at &lt; DATE_SUB(NOW(), INTERVAL 2 HOUR)
                        THEN 1 ELSE 0 END AS overdue
            FROM wms_outbound_order o
            LEFT JOIN wms_wave w ON w.id = o.wave_id
            LEFT JOIN wms_warehouse wh ON wh.id = o.warehouse_id
            WHERE 1 = 1
            <if test="kw != null and kw != ''">
                AND (o.order_no LIKE CONCAT('%', #{kw}, '%') OR o.customer LIKE CONCAT('%', #{kw}, '%'))
            </if>
            <if test="status != null and status != ''"> AND o.status = #{status} </if>
            <if test="overdue != null and overdue">
                AND o.status = '待分配' AND o.created_at &lt; DATE_SUB(NOW(), INTERVAL 2 HOUR)
            </if>
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY o.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectOrderPage(Page<Map<String, Object>> page,
                                               @Param("kw") String kw,
                                               @Param("status") String status,
                                               @Param("overdue") Boolean overdue,
                                               @Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT i.id, i.order_id AS orderId, i.sku_id AS skuId, i.location_id AS locationId,
                   i.qty, i.picked_qty AS pickedQty,
                   CASE WHEN i.price IS NOT NULL AND i.price > 0 THEN i.price ELSE s.price END AS price,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone
            FROM wms_outbound_item i
            JOIN wms_sku s ON s.id = i.sku_id
            JOIN wms_location l ON l.id = i.location_id
            WHERE i.order_id = #{orderId}
            ORDER BY i.id
            """)
    List<Map<String, Object>> selectItems(@Param("orderId") Long orderId);

    /**
     * 波次下的出库单（拣货任务）
     */
    @Select("""
            <script>
            SELECT o.id, o.order_no AS orderNo, o.customer, o.status, o.total_qty AS totalQty,
                   o.amount, o.created_at AS createdAt
            FROM wms_outbound_order o
            WHERE o.wave_id = #{waveId} AND o.status &lt;&gt; '已取消'
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY o.id
            </script>
            """)
    List<Map<String, Object>> selectWaveOrders(@Param("waveId") Long waveId,
                                               @Param("warehouseId") Long warehouseId);

    /**
     * 已有客户列表，用于新建出库单时下拉选择
     */
    @Select("""
            <script>
            SELECT DISTINCT o.customer
            FROM wms_outbound_order o
            WHERE o.customer IS NOT NULL AND o.customer &lt;&gt; ''
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY o.customer
            </script>
            """)
    List<String> selectCustomers(@Param("warehouseId") Long warehouseId);
}
