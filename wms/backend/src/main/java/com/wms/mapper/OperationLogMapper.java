package com.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    @Select("""
            <script>
            SELECT l.id, l.user_id AS userId, l.username, l.real_name AS realName, l.role,
                   r.name AS roleName,
                   l.warehouse_id AS warehouseId, w.name AS warehouseName,
                   l.module, l.action, l.detail, l.ip, l.created_at AS createdAt
            FROM wms_operation_log l
            LEFT JOIN wms_warehouse w ON w.id = l.warehouse_id
            LEFT JOIN wms_role r ON r.code = l.role
            <where>
                <if test="warehouseId != null">AND l.warehouse_id = #{warehouseId}</if>
                <if test="module != null and module != ''">AND l.module = #{module}</if>
                <if test="kw != null and kw != ''">
                    AND (l.username LIKE CONCAT('%', #{kw}, '%')
                         OR l.real_name LIKE CONCAT('%', #{kw}, '%')
                         OR l.action LIKE CONCAT('%', #{kw}, '%')
                         OR l.detail LIKE CONCAT('%', #{kw}, '%'))
                </if>
            </where>
            ORDER BY l.id DESC
            </script>
            """)
    IPage<Map<String, Object>> selectLogPage(Page<?> page,
                                             @Param("kw") String kw,
                                             @Param("module") String module,
                                             @Param("warehouseId") Long warehouseId);
}
