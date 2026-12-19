package com.example.webwork.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.webwork.order.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    @Select("""
            SELECT o.*,
                   c.customer_name,
                   s.station_name,
                   t.technician_name
            FROM work_order o
            LEFT JOIN customer c ON c.id = o.customer_id AND c.deleted = 0
            LEFT JOIN station s ON s.id = o.station_id AND s.deleted = 0
            LEFT JOIN technician t ON t.id = o.technician_id AND t.deleted = 0
            WHERE o.deleted = 0
              AND (#{keyword} IS NULL OR #{keyword} = ''
                   OR o.order_no LIKE CONCAT('%', #{keyword}, '%')
                   OR c.customer_name LIKE CONCAT('%', #{keyword}, '%')
                   OR o.appliance_type LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{status} IS NULL OR #{status} = '' OR o.status = #{status})
            ORDER BY o.created_at DESC, o.id DESC
            """)
    IPage<WorkOrder> selectOrderPage(IPage<WorkOrder> page,
                                     @Param("keyword") String keyword,
                                     @Param("status") String status);

    @Select("""
            SELECT o.*,
                   c.customer_name,
                   s.station_name,
                   t.technician_name
            FROM work_order o
            LEFT JOIN customer c ON c.id = o.customer_id AND c.deleted = 0
            LEFT JOIN station s ON s.id = o.station_id AND s.deleted = 0
            LEFT JOIN technician t ON t.id = o.technician_id AND t.deleted = 0
            WHERE o.id = #{id} AND o.deleted = 0
            """)
    WorkOrder selectOrderDetail(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM work_order WHERE deleted = 0")
    long countAll();

    @Select("SELECT COUNT(*) FROM work_order WHERE deleted = 0 AND status = #{status}")
    long countByStatus(@Param("status") String status);
}
