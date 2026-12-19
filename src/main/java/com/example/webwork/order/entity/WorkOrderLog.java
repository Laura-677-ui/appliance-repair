package com.example.webwork.order.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_log")
public class WorkOrderLog {

    private Long id;

    private Long orderId;

    private Long operatorId;

    private String fromStatus;

    private String toStatus;

    private String content;

    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String operatorName;
}
