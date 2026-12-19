package com.example.webwork.customer.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.webwork.common.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer")
public class Customer extends BaseEntity {

    @NotBlank(message = "客户姓名不能为空")
    private String customerName;

    @NotBlank(message = "联系电话不能为空")
    private String phone;

    private String address;
}
