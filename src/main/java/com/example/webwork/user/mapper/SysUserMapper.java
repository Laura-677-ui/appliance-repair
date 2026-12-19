package com.example.webwork.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.webwork.user.entity.SysUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("""
            SELECT r.role_code
            FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
            """)
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT r.role_name
            FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
            """)
    List<String> findRoleNamesByUserId(@Param("userId") Long userId);

    @Select("SELECT id FROM sys_role WHERE role_code = #{roleCode}")
    Long findRoleIdByCode(@Param("roleCode") String roleCode);

    @Insert("INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    void addRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
