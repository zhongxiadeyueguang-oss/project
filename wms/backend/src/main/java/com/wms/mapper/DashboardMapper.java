package com.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    @Select("""
            SELECT
              (SELECT COUNT(*) FROM wms_inbound_order
                 WHERE DATE(created_at) = CURDATE()
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS todayInbound,
              (SELECT COUNT(*) FROM wms_outbound_order
                 WHERE DATE(created_at) = CURDATE()
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS todayOutbound,
              (SELECT COUNT(*) FROM wms_outbound_order
                 WHERE status IN ('待分配','拣货中','待出库')
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS pendingOutbound,
              (SELECT COUNT(*) FROM wms_wave
                 WHERE status = '待拣货'
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS pendingWave,
              (SELECT COALESCE(SUM(i.qty), 0) FROM wms_inventory i
                 JOIN wms_location l ON l.id = i.location_id
                 WHERE (#{warehouseId} IS NULL OR l.warehouse_id = #{warehouseId})) AS totalStock,
              (SELECT COALESCE(SUM(st.amount), 0) FROM wms_settlement st
                 JOIN wms_outbound_order o ON o.order_no = st.biz_no
                 WHERE st.status = '待结算'
                   AND (#{warehouseId} IS NULL OR o.warehouse_id = #{warehouseId})) AS pendingAmount,
              (SELECT COUNT(*) FROM wms_inbound_order
                 WHERE DATE(created_at) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS yestInbound,
              (SELECT COUNT(*) FROM wms_outbound_order
                 WHERE DATE(created_at) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
                   AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})) AS yestOutbound,
              (SELECT COUNT(DISTINCT t.sku_id) FROM (
                  SELECT l2.warehouse_id AS wid, i2.sku_id AS sku_id, SUM(i2.qty - i2.locked_qty) AS q
                  FROM wms_inventory i2
                  JOIN wms_location l2 ON l2.id = i2.location_id
                  WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                  GROUP BY l2.warehouse_id, i2.sku_id
              ) t
              JOIN wms_sku s ON s.id = t.sku_id
              WHERE t.q < s.safe_stock) AS lowStockCount,
              (SELECT COUNT(*) FROM wms_inventory i3
                 JOIN wms_location l3 ON l3.id = i3.location_id
                 WHERE (#{warehouseId} IS NULL OR l3.warehouse_id = #{warehouseId})
                   AND EXISTS (
                       SELECT 1 FROM (
                           SELECT l2.warehouse_id AS wid, i2.sku_id AS sid, SUM(i2.qty - i2.locked_qty) AS q
                           FROM wms_inventory i2
                           JOIN wms_location l2 ON l2.id = i2.location_id
                           WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                           GROUP BY l2.warehouse_id, i2.sku_id
                       ) t
                       JOIN wms_sku s2 ON s2.id = t.sid
                       WHERE t.wid = l3.warehouse_id AND t.sid = i3.sku_id AND t.q < s2.safe_stock
                   )) AS lowStockRecords
            """)
    Map<String, Object> selectOverview(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT DATE(created_at) AS d, COUNT(*) AS c
            FROM wms_inbound_order
            WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
              AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})
            GROUP BY DATE(created_at)
            """)
    List<Map<String, Object>> selectInboundTrend(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT DATE(created_at) AS d, COUNT(*) AS c
            FROM wms_outbound_order
            WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
              AND (#{warehouseId} IS NULL OR warehouse_id = #{warehouseId})
            GROUP BY DATE(created_at)
            """)
    List<Map<String, Object>> selectOutboundTrend(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT s.category AS name, COALESCE(SUM(i.qty), 0) AS value
            FROM wms_inventory i
            JOIN wms_sku s ON s.id = i.sku_id
            JOIN wms_location l ON l.id = i.location_id
            WHERE (#{warehouseId} IS NULL OR l.warehouse_id = #{warehouseId})
            GROUP BY s.category
            ORDER BY value DESC
            """)
    List<Map<String, Object>> selectCategoryStock(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT s.id AS skuId, s.sku_code AS skuCode, s.goods_name AS goodsName, s.unit,
                   s.safe_stock AS safeStock,
                   (i.qty - i.locked_qty) AS qty, i.location_id AS locationId, l.code AS locationCode, l.zone,
                   wh.name AS warehouseName
            FROM wms_inventory i
            JOIN wms_location l ON l.id = i.location_id
            JOIN wms_warehouse wh ON wh.id = l.warehouse_id
            JOIN wms_sku s ON s.id = i.sku_id
            WHERE (#{warehouseId} IS NULL OR l.warehouse_id = #{warehouseId})
              AND EXISTS (
                  SELECT 1 FROM (
                      SELECT l2.warehouse_id AS wid, i2.sku_id AS sid, SUM(i2.qty - i2.locked_qty) AS q
                      FROM wms_inventory i2
                      JOIN wms_location l2 ON l2.id = i2.location_id
                      WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                      GROUP BY l2.warehouse_id, i2.sku_id
                  ) t
                  JOIN wms_sku s2 ON s2.id = t.sid
                  WHERE t.wid = l.warehouse_id AND t.sid = i.sku_id AND t.q < s2.safe_stock
              )
            ORDER BY (i.qty - i.locked_qty) ASC, s.sku_code
            LIMIT 6
            """)
    List<Map<String, Object>> selectLowStock(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT o.id, o.order_no AS orderNo, o.customer, o.status, o.total_qty AS totalQty,
                   o.amount, o.created_at AS createdAt
            FROM wms_outbound_order o
            WHERE (#{warehouseId} IS NULL OR o.warehouse_id = #{warehouseId})
            ORDER BY o.created_at DESC, o.id DESC
            LIMIT 6
            """)
    List<Map<String, Object>> selectRecentOutbound(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT o.id, o.order_no AS orderNo, s.name AS supplierName, o.type, o.status,
                   o.total_qty AS totalQty, o.created_at AS createdAt
            FROM wms_inbound_order o
            LEFT JOIN wms_supplier s ON s.id = o.supplier_id
            WHERE (#{warehouseId} IS NULL OR o.warehouse_id = #{warehouseId})
            ORDER BY o.created_at DESC, o.id DESC
            LIMIT 6
            """)
    List<Map<String, Object>> selectRecentInbound(@Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT l.zone, COALESCE(SUM(i.qty), 0) AS qty
            FROM wms_location l
            LEFT JOIN wms_inventory i ON i.location_id = l.id
            WHERE (#{warehouseId} IS NULL OR l.warehouse_id = #{warehouseId})
            GROUP BY l.zone
            ORDER BY l.zone
            """)
    List<Map<String, Object>> selectZoneStock(@Param("warehouseId") Long warehouseId);
}
