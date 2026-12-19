package com.example.webwork.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_role")
public class SysRole {

    private Long id;

    private String roleCode;

    private String roleName;
}
