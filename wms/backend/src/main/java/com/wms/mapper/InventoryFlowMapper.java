package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.InventoryFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Map;

@Mapper
public interface InventoryFlowMapper extends BaseMapper<InventoryFlow> {

    @Select("""
            <script>
            SELECT f.id, f.biz_type AS bizType, f.biz_no AS bizNo, f.change_qty AS changeQty,
                   f.before_qty AS beforeQty, f.after_qty AS afterQty, f.batch_no AS batchNo,
                   f.remark, f.created_at AS createdAt,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone,
                   w.id AS warehouseId, w.name AS warehouseName
            FROM wms_inventory_flow f
            JOIN wms_sku s ON s.id = f.sku_id
            JOIN wms_location l ON l.id = f.location_id
            JOIN wms_warehouse w ON w.id = f.warehouse_id
            WHERE 1 = 1
            <if test="warehouseId != null"> AND f.warehouse_id = #{warehouseId} </if>
            <if test="skuId != null"> AND f.sku_id = #{skuId} </if>
            <if test="locationId != null"> AND f.location_id = #{locationId} </if>
            <if test="bizType != null and bizType != ''"> AND f.biz_type = #{bizType} </if>
            <if test="start != null"> AND f.created_at &gt;= #{start} </if>
            <if test="end != null"> AND f.created_at &lt;= #{end} </if>
            <if test="kw != null and kw != ''">
                AND (s.sku_code LIKE CONCAT('%', #{kw}, '%')
                     OR s.goods_name LIKE CONCAT('%', #{kw}, '%')
                     OR f.biz_no LIKE CONCAT('%', #{kw}, '%'))
            </if>
            ORDER BY f.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectFlowPage(Page<Map<String, Object>> page,
                                              @Param("warehouseId") Long warehouseId,
                                              @Param("skuId") Long skuId,
                                              @Param("locationId") Long locationId,
                                              @Param("bizType") String bizType,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end,
                                              @Param("kw") String kw);
}
