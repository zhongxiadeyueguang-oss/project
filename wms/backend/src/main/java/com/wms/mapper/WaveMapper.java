package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Wave;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface WaveMapper extends BaseMapper<Wave> {

    /**
     * 波次列表：带订单数、总件数、已拣件数
     */
    @Select("""
            <script>
            SELECT w.id, w.wave_no AS waveNo, w.status, w.picker_id AS pickerId,
                   w.warehouse_id AS warehouseId,
                   COALESCE(u.real_name, u.username, w.picker) AS picker,
                   w.created_at AS createdAt, w.finished_at AS finishedAt, wh.name AS warehouseName,
                   COUNT(DISTINCT o.id) AS orderCount,
                   COALESCE(SUM(oi.qty), 0) AS totalQty,
                   COALESCE(SUM(oi.picked_qty), 0) AS pickedQty
            FROM wms_wave w
            LEFT JOIN wms_warehouse wh ON wh.id = w.warehouse_id
            LEFT JOIN wms_user u ON u.id = w.picker_id
            LEFT JOIN wms_outbound_order o ON o.wave_id = w.id AND o.status &lt;&gt; '已取消'
            LEFT JOIN wms_outbound_item oi ON oi.order_id = o.id
            WHERE 1 = 1
            <if test="warehouseId != null"> AND w.warehouse_id = #{warehouseId} </if>
            GROUP BY w.id, w.wave_no, w.status, w.picker, w.picker_id, w.warehouse_id,
                     u.real_name, u.username, w.created_at, w.finished_at, wh.name
            ORDER BY w.id DESC
            </script>
            """)
    List<Map<String, Object>> selectWaveList(@Param("warehouseId") Long warehouseId);

    /**
     * 波次列表分页
     */
    @Select("""
            <script>
            SELECT w.id, w.wave_no AS waveNo, w.status, w.picker_id AS pickerId,
                   w.warehouse_id AS warehouseId,
                   COALESCE(u.real_name, u.username, w.picker) AS picker,
                   w.created_at AS createdAt, w.finished_at AS finishedAt, wh.name AS warehouseName,
                   COUNT(DISTINCT o.id) AS orderCount,
                   COALESCE(SUM(oi.qty), 0) AS totalQty,
                   COALESCE(SUM(oi.picked_qty), 0) AS pickedQty
            FROM wms_wave w
            LEFT JOIN wms_warehouse wh ON wh.id = w.warehouse_id
            LEFT JOIN wms_user u ON u.id = w.picker_id
            LEFT JOIN wms_outbound_order o ON o.wave_id = w.id AND o.status &lt;&gt; '已取消'
            LEFT JOIN wms_outbound_item oi ON oi.order_id = o.id
            WHERE 1 = 1
            <if test="warehouseId != null"> AND w.warehouse_id = #{warehouseId} </if>
            GROUP BY w.id, w.wave_no, w.status, w.picker, w.picker_id, w.warehouse_id,
                     u.real_name, u.username, w.created_at, w.finished_at, wh.name
            ORDER BY w.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectWavePage(Page<Map<String, Object>> page,
                                              @Param("warehouseId") Long warehouseId);

    /**
     * 波次拣货明细
     */
    @Select("""
            <script>
            SELECT oi.id, oi.order_id AS orderId, oi.sku_id AS skuId, oi.location_id AS locationId,
                   oi.qty, oi.picked_qty AS pickedQty,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone,
                   o.order_no AS orderNo, o.customer
            FROM wms_outbound_item oi
            JOIN wms_outbound_order o ON o.id = oi.order_id
            JOIN wms_sku s ON s.id = oi.sku_id
            JOIN wms_location l ON l.id = oi.location_id
            WHERE o.wave_id = #{waveId} AND o.status &lt;&gt; '已取消'
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY l.zone, l.code, oi.id
            </script>
            """)
    List<Map<String, Object>> selectWaveItems(@Param("waveId") Long waveId,
                                              @Param("warehouseId") Long warehouseId);
}
