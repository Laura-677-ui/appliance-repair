package com.example.webwork.station.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.webwork.common.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("station")
public class Station extends BaseEntity {

    @NotBlank(message = "站点名称不能为空")
    private String stationName;

    private String address;

    private String phone;
}
