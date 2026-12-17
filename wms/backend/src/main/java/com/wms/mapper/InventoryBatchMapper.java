package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wms.entity.InventoryBatch;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryBatchMapper extends BaseMapper<InventoryBatch> {

    @Select("""
            <script>
            SELECT b.id, b.sku_id AS skuId, b.location_id AS locationId, b.batch_no AS batchNo,
                   b.production_date AS productionDate, b.expire_date AS expireDate, b.qty,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.unit,
                   l.code AS locationCode
            FROM wms_inventory_batch b
            JOIN wms_sku s ON s.id = b.sku_id
            JOIN wms_location l ON l.id = b.location_id
            WHERE 1 = 1
            <if test="skuId != null"> AND b.sku_id = #{skuId} </if>
            <if test="locationId != null"> AND b.location_id = #{locationId} </if>
            <if test="warehouseId != null"> AND l.warehouse_id = #{warehouseId} </if>
            ORDER BY (b.expire_date IS NULL), b.expire_date, b.id
            </script>
            """)
    List<Map<String, Object>> selectBatchList(@Param("skuId") Long skuId,
                                              @Param("locationId") Long locationId,
                                              @Param("warehouseId") Long warehouseId);

    /** 批次库存原子累加（盘盈/入库补批次用） */
    @Update("UPDATE wms_inventory_batch SET qty = qty + #{qty} WHERE id = #{id}")
    int increaseQty(@Param("id") Long id, @Param("qty") int qty);

    /** 批次库存原子扣减，仅当余额充足时成功（返回 0 表示不足/并发已变动） */
    @Update("UPDATE wms_inventory_batch SET qty = qty - #{qty} WHERE id = #{id} AND qty >= #{qty}")
    int decreaseQty(@Param("id") Long id, @Param("qty") int qty);

    /**
     * 入库写批次：不存在则插入，存在则原子累加，并回填缺失的效期字段。
     * 依赖唯一键 uk_sku_location_batch 保证并发安全。
     */
    @Insert("INSERT INTO wms_inventory_batch (sku_id, location_id, batch_no, production_date, expire_date, qty) " +
            "VALUES (#{skuId}, #{locationId}, #{batchNo}, #{productionDate}, #{expireDate}, #{qty}) " +
            "ON DUPLICATE KEY UPDATE qty = qty + VALUES(qty), " +
            "production_date = COALESCE(production_date, VALUES(production_date)), " +
            "expire_date = COALESCE(expire_date, VALUES(expire_date))")
    int upsertIncrease(@Param("skuId") Long skuId, @Param("locationId") Long locationId,
                       @Param("batchNo") String batchNo,
                       @Param("productionDate") LocalDate productionDate,
                       @Param("expireDate") LocalDate expireDate,
                       @Param("qty") int qty);
}
