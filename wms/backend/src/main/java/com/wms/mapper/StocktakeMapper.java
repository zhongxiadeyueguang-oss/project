package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Stocktake;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface StocktakeMapper extends BaseMapper<Stocktake> {

    @Select("""
            <script>
            SELECT t.id, t.plan_no AS planNo, t.location_id AS locationId, t.sku_id AS skuId,
                   t.system_qty AS systemQty, t.actual_qty AS actualQty, t.diff, t.status,
                   t.created_at AS createdAt, t.finished_at AS finishedAt,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone, w.name AS warehouseName
            FROM wms_stocktake t
            JOIN wms_sku s ON s.id = t.sku_id
            JOIN wms_location l ON l.id = t.location_id
            JOIN wms_warehouse w ON w.id = l.warehouse_id
            WHERE 1 = 1
            <if test="kw != null and kw != ''">
                AND (t.plan_no LIKE CONCAT('%', #{kw}, '%') OR s.sku_code LIKE CONCAT('%', #{kw}, '%'))
            </if>
            <if test="status != null and status != ''"> AND t.status = #{status} </if>
            <if test="warehouseId != null"> AND l.warehouse_id = #{warehouseId} </if>
            ORDER BY t.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectPage(Page<Map<String, Object>> page,
                                          @Param("kw") String kw,
                                          @Param("status") String status,
                                          @Param("warehouseId") Long warehouseId);

    /**
     * 盘点计划的全部明细（整计划录入实盘时使用）
     */
    @Select("""
            SELECT t.id, t.plan_no AS planNo, t.location_id AS locationId, t.sku_id AS skuId,
                   t.system_qty AS systemQty, t.actual_qty AS actualQty, t.diff, t.status,
                   t.created_at AS createdAt, t.finished_at AS finishedAt,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone, l.warehouse_id AS warehouseId,
                   w.name AS warehouseName,
                   COALESCE(i.qty, 0) AS currentQty, COALESCE(i.locked_qty, 0) AS lockedQty
            FROM wms_stocktake t
            JOIN wms_sku s ON s.id = t.sku_id
            JOIN wms_location l ON l.id = t.location_id
            JOIN wms_warehouse w ON w.id = l.warehouse_id
            LEFT JOIN wms_inventory i ON i.sku_id = t.sku_id AND i.location_id = t.location_id
            WHERE t.plan_no = #{planNo}
            ORDER BY t.id
            """)
    java.util.List<Map<String, Object>> selectPlan(@Param("planNo") String planNo);
}
