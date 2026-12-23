package com.company.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.system.entity.SysUserDept;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Set;

public interface SysUserDeptMapper extends BaseMapper<SysUserDept> {

    /**
     * 查询用户关联的部门ID
     */
    @Select("select dept_id from sys_user_dept where user_id = #{userId}")
    Set<Integer> listDeptIdByUserId(@Param("userId") Integer userId);

    /**
     * 查询部门关联的用户ID
     */
    @Select("select user_id from sys_user_dept where dept_id = #{deptId}")
    Set<Integer> listUserIdByDeptId(@Param("deptId") Integer deptId);

    /**
     * 批量新增用户和部门关联
     */
    Integer grant(@Param("userId") Integer userId, @Param("deptIds") Set<Integer> deptIds);

    /**
     * 批量删除用户和部门关联
     */
    Integer revoke(@Param("userId") Integer userId, @Param("deptIds") Set<Integer> deptIds);

}
