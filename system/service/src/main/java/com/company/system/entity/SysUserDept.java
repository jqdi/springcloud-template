package com.company.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import com.company.datasource.mybatisplus.activerecord.AuditableModel;

import lombok.Data;

/**
 * 用户和部门关联
 *
 * @author JQ棣
 * @date 2026-12-21
 */
@Data
@TableName("sys_user_dept")
public class SysUserDept extends AuditableModel<SysUserDept> {

    /**
     * id
     */
    private Integer id;

    /**
     * 用户ID(user_info.id)
     */
    private Integer userId;

    /**
     * 部门ID(sys_dept.id)
     */
    private Integer deptId;

    /**
     * 备注
     */
    private String remark;

}
