package com.example.webwork.technician.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.webwork.common.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("technician")
public class Technician extends BaseEntity {

    @NotBlank(message = "维修人员姓名不能为空")
    private String technicianName;

    private String phone;

    private Long stationId;

    private String skill;

    private String status;

    @TableField(exist = false)
    private String stationName;
}
