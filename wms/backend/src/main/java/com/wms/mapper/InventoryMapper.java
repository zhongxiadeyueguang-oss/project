package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Map;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("""
            <script>
            SELECT i.id, i.sku_id AS skuId, i.location_id AS locationId, i.qty, i.locked_qty AS lockedQty,
                   i.updated_at AS updatedAt,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.category, s.spec, s.unit,
                   s.price, s.safe_stock AS safeStock,
                   l.code AS locationCode, l.zone,
                   w.id AS warehouseId, w.name AS warehouseName,
                   EXISTS (
                       SELECT 1 FROM (
                           SELECT l2.warehouse_id AS wid, i2.sku_id AS sid, SUM(i2.qty - i2.locked_qty) AS q
                           FROM wms_inventory i2
                           JOIN wms_location l2 ON l2.id = i2.location_id
                           WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                           GROUP BY l2.warehouse_id, i2.sku_id
                       ) t
                       JOIN wms_sku s2 ON s2.id = t.sid
                       WHERE t.wid = l.warehouse_id AND t.sid = i.sku_id AND t.q &lt; s2.safe_stock
                   ) AS warningFlag
            FROM wms_inventory i
            JOIN wms_sku s ON s.id = i.sku_id
            JOIN wms_location l ON l.id = i.location_id
            JOIN wms_warehouse w ON w.id = l.warehouse_id
            WHERE 1 = 1
            <if test="kw != null and kw != ''">
                AND (s.sku_code LIKE CONCAT('%', #{kw}, '%') OR s.goods_name LIKE CONCAT('%', #{kw}, '%'))
            </if>
            <if test="warehouseId != null"> AND w.id = #{warehouseId} </if>
            <if test="category != null and category != ''"> AND s.category = #{category} </if>
            <if test="warning != null and warning">
                AND EXISTS (
                    SELECT 1 FROM (
                        SELECT l2.warehouse_id AS wid, i2.sku_id AS sid, SUM(i2.qty - i2.locked_qty) AS q
                        FROM wms_inventory i2
                        JOIN wms_location l2 ON l2.id = i2.location_id
                        WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                        GROUP BY l2.warehouse_id, i2.sku_id
                    ) t
                    JOIN wms_sku s3 ON s3.id = t.sid
                    WHERE t.wid = l.warehouse_id AND t.sid = i.sku_id AND t.q &lt; s3.safe_stock
                )
            </if>
            ORDER BY s.sku_code, l.code
            </script>
            """)
    IPage<Map<String, Object>> selectInventoryPage(Page<Map<String, Object>> page,
                                                   @Param("kw") String kw,
                                                   @Param("warehouseId") Long warehouseId,
                                                   @Param("category") String category,
                                                   @Param("warning") Boolean warning);

    /**
     * 低于安全库存的 SKU 数量（按仓库 + SKU 分别判断，不跨仓合并）
     */
    @Select("""
            SELECT COUNT(DISTINCT t.sku_id) FROM (
                SELECT l2.warehouse_id AS wid, i2.sku_id, SUM(i2.qty - i2.locked_qty) AS q
                FROM wms_inventory i2
                JOIN wms_location l2 ON l2.id = i2.location_id
                WHERE (#{warehouseId} IS NULL OR l2.warehouse_id = #{warehouseId})
                GROUP BY l2.warehouse_id, i2.sku_id
            ) t
            JOIN wms_sku s ON s.id = t.sku_id
            WHERE t.q < s.safe_stock
            """)
    long selectWarningSkuCount(@Param("warehouseId") Long warehouseId);

    /**
     * 入库加库存：存在则累加，不存在则返回 0 由业务层插入
     */
    @Update("UPDATE wms_inventory SET qty = qty + #{qty}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND location_id = #{locationId}")
    int increaseQty(@Param("skuId") Long skuId, @Param("locationId") Long locationId,
                    @Param("qty") int qty);

    /**
     * 出库锁库：可用库存充足才成功，返回受影响行数（0 表示库存不足）
     */
    @Update("UPDATE wms_inventory SET locked_qty = locked_qty + #{qty}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND location_id = #{locationId} " +
            "AND qty - locked_qty >= #{qty}")
    int lockQty(@Param("skuId") Long skuId, @Param("locationId") Long locationId, @Param("qty") int qty);

    /**
     * 释放锁定库存
     */
    @Update("UPDATE wms_inventory SET locked_qty = GREATEST(locked_qty - #{qty}, 0), version = version + 1 " +
            "WHERE sku_id = #{skuId} AND location_id = #{locationId}")
    int unlockQty(@Param("skuId") Long skuId, @Param("locationId") Long locationId, @Param("qty") int qty);

    /**
     * 出库扣减：同时扣实物与锁定
     */
    @Update("UPDATE wms_inventory SET qty = qty - #{qty}, locked_qty = GREATEST(locked_qty - #{qty}, 0), " +
            "version = version + 1 WHERE sku_id = #{skuId} AND location_id = #{locationId} AND qty >= #{qty}")
    int deductQty(@Param("skuId") Long skuId, @Param("locationId") Long locationId, @Param("qty") int qty);

    /**
     * 盘点调整：按差异原子增减（而非覆盖），避免并发丢失更新；qty + diff 不能为负
     */
    @Update("UPDATE wms_inventory SET qty = qty + #{diff}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND location_id = #{locationId} AND qty + #{diff} >= 0")
    int adjustQtyBy(@Param("skuId") Long skuId, @Param("locationId") Long locationId, @Param("diff") int diff);

    @Select("""
            SELECT COALESCE(SUM(i.qty), 0) AS totalStock,
                   COALESCE(SUM(i.locked_qty), 0) AS totalLocked,
                   COUNT(*) AS recordCount,
                   COUNT(DISTINCT i.sku_id) AS skuCount,
                   COUNT(DISTINCT i.location_id) AS locationCount
            FROM wms_inventory i
            JOIN wms_location l ON l.id = i.location_id
            WHERE (#{warehouseId} IS NULL OR l.warehouse_id = #{warehouseId})
            """)
    Map<String, Object> selectSummary(@Param("warehouseId") Long warehouseId);
}
