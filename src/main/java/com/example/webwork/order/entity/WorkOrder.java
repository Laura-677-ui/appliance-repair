package com.example.webwork.order.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.webwork.common.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order")
public class WorkOrder extends BaseEntity {

    private String orderNo;

    @NotNull(message = "请选择客户")
    private Long customerId;

    @NotBlank(message = "家电类型不能为空")
    private String applianceType;

    private String brand;

    @NotBlank(message = "故障描述不能为空")
    @Size(max = 500, message = "故障描述不能超过 500 字")
    private String faultDescription;

    private Long stationId;

    private Long technicianId;

    private String status;

    private String warrantyType;

    private String repairDescription;

    private BigDecimal amount;

    private String remark;

    @TableField(exist = false)
    private String customerName;

    @TableField(exist = false)
    private String stationName;

    @TableField(exist = false)
    private String technicianName;

    @TableField(exist = false)
    private String statusName;

    @TableField(exist = false)
    private String warrantyTypeName;
}
