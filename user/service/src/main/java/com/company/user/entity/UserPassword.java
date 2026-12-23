package com.company.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.datasource.mybatisplus.activerecord.AuditableModel;

import lombok.Data;

/**
 * 用户密码
 * 
 * @author CodeGenerator
 * @date 2023-04-14
 */
@Data
@TableName("user_password")
public class UserPassword extends AuditableModel<UserPassword> {

    /**
     * id
     */
    private Integer id;

    /**
     * user_info.id
     */
    private Integer userId;

    /**
     * 密码
     */
    private String password;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 过期后登录次数
     */
    private Integer expireLoginTimes;

    /**
     * 备注
     */
    private String remark;

}