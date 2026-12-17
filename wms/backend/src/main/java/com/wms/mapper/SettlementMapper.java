package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Settlement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface SettlementMapper extends BaseMapper<Settlement> {

    @Select("""
            <script>
            SELECT st.id, st.biz_no AS bizNo, st.biz_type AS bizType, st.amount, st.status,
                   st.created_at AS createdAt, o.customer, wh.name AS warehouseName
            FROM wms_settlement st
            LEFT JOIN wms_outbound_order o ON o.order_no = st.biz_no
            LEFT JOIN wms_warehouse wh ON wh.id = o.warehouse_id
            WHERE 1 = 1
            <if test="kw != null and kw != ''">
                AND (st.biz_no LIKE CONCAT('%', #{kw}, '%') OR o.customer LIKE CONCAT('%', #{kw}, '%'))
            </if>
            <if test="status != null and status != ''"> AND st.status = #{status} </if>
            <if test="warehouseId != null"> AND o.warehouse_id = #{warehouseId} </if>
            ORDER BY st.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectPage(Page<Map<String, Object>> page,
                                          @Param("kw") String kw,
                                          @Param("status") String status,
                                          @Param("warehouseId") Long warehouseId);

    @Select("""
            SELECT COALESCE(SUM(CASE WHEN st.status = '待结算' THEN st.amount ELSE 0 END), 0) AS pendingAmount,
                   COALESCE(SUM(CASE WHEN st.status = '已结算' THEN st.amount ELSE 0 END), 0) AS settledAmount,
                   COUNT(CASE WHEN st.status = '待结算' THEN 1 END) AS pendingCount,
                   COUNT(CASE WHEN st.status = '已结算' THEN 1 END) AS settledCount
            FROM wms_settlement st
            JOIN wms_outbound_order o ON o.order_no = st.biz_no
            WHERE (#{warehouseId} IS NULL OR o.warehouse_id = #{warehouseId})
            """)
    Map<String, Object> selectSummary(@Param("warehouseId") Long warehouseId);
}
