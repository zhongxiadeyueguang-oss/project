package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wms.entity.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LocationMapper extends BaseMapper<Location> {

    /**
     * 库位可视化数据：库位 + 所属仓库 + 已存放数量 + SKU 种类数
     */
    @Select("""
            <script>
            SELECT l.id, l.code, l.zone, l.type, l.capacity, l.status,
                   l.warehouse_id AS warehouseId, w.name AS warehouseName,
                   COALESCE(SUM(i.qty), 0) AS qty,
                   COUNT(DISTINCT i.sku_id) AS skuCount
            FROM wms_location l
            JOIN wms_warehouse w ON w.id = l.warehouse_id
            LEFT JOIN wms_inventory i ON i.location_id = l.id
            <where>
                <if test="warehouseId != null"> AND l.warehouse_id = #{warehouseId} </if>
                <if test="zone != null and zone != ''"> AND l.zone = #{zone} </if>
            </where>
            GROUP BY l.id, l.code, l.zone, l.type, l.capacity, l.status, l.warehouse_id, w.name
            ORDER BY l.warehouse_id, l.zone, l.code
            </script>
            """)
    List<Map<String, Object>> selectLocationMap(@Param("warehouseId") Long warehouseId,
                                                @Param("zone") String zone);

    /**
     * 库位 + 商品明细（盘点、库位详情）
     */
    @Select("""
            SELECT i.id AS inventoryId, i.sku_id AS skuId, i.qty, i.locked_qty AS lockedQty,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit, s.safe_stock AS safeStock,
                   l.code AS locationCode, l.id AS locationId
            FROM wms_inventory i
            JOIN wms_sku s ON s.id = i.sku_id
            JOIN wms_location l ON l.id = i.location_id
            WHERE l.id = #{locationId}
            ORDER BY s.sku_code
            """)
    List<Map<String, Object>> selectLocationStock(@Param("locationId") Long locationId);
}
