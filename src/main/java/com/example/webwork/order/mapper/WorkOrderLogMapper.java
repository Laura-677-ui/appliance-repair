package com.example.webwork.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.webwork.order.entity.WorkOrderLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WorkOrderLogMapper extends BaseMapper<WorkOrderLog> {

    @Select("""
            SELECT l.*, u.real_name AS operator_name
            FROM work_order_log l
            LEFT JOIN sys_user u ON u.id = l.operator_id AND u.deleted = 0
            WHERE l.order_id = #{orderId}
            ORDER BY l.created_at DESC, l.id DESC
            """)
    List<WorkOrderLog> findByOrderId(@Param("orderId") Long orderId);
}
