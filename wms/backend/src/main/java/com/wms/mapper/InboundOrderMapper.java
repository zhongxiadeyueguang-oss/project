package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.InboundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface InboundOrderMapper extends BaseMapper<InboundOrder> {

    @Select("""
            <script>
            SELECT o.id, o.order_no AS orderNo, o.supplier_id AS supplierId, o.type, o.status,
                   o.total_qty AS totalQty, o.remark, o.created_at AS createdAt, o.finished_at AS finishedAt,
                   o.warehouse_id AS warehouseId, wh.name AS warehouseName,
                   s.name AS supplierName
            FROM wms_inbound_order o
            LEFT JOIN wms_supplier s ON s.id = o.supplier_id
            LEFT JOIN wms_warehouse wh ON wh.id = o.warehouse_id
            WHERE 1 = 1
            <if test="kw != null and kw != ''">
                AND (o.order_no LIKE CONCAT('%', #{kw}, '%') OR s.name LIKE CONCAT('%', #{kw}, '%'))
            </if>
            <if test="status != null and status != ''"> AND o.status = #{status} </if>
            <if test="type != null and type != ''"> AND o.type = #{type} </if>
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY o.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectOrderPage(Page<Map<String, Object>> page,
                                               @Param("kw") String kw,
                                               @Param("status") String status,
                                               @Param("type") String type,
                                               @Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT i.id, i.order_id AS orderId, i.sku_id AS skuId, i.location_id AS locationId,
                   i.qty, i.batch_no AS batchNo,
                   DATE_FORMAT(i.production_date, '%Y-%m-%d') AS productionDate,
                   DATE_FORMAT(i.expire_date, '%Y-%m-%d') AS expireDate,
                   s.sku_code AS skuCode, s.goods_name AS goodsName, s.spec, s.unit,
                   l.code AS locationCode, l.zone
            FROM wms_inbound_item i
            JOIN wms_sku s ON s.id = i.sku_id
            JOIN wms_location l ON l.id = i.location_id
            WHERE i.order_id = #{orderId}
            ORDER BY i.id
            """)
    List<Map<String, Object>> selectItems(@Param("orderId") Long orderId);
}
