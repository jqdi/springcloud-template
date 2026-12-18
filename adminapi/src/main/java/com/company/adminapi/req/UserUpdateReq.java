package com.company.adminapi.req;

import javax.validation.constraints.NotBlank;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Data
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateReq {

    /**
     * id
     */
    private Integer id;

    /**
     * 账号
     */
//    private String account; // 账号不可修改

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 手机号码
     */
    private String phonenumber;

    /**
     * 用户性别(0:男,1:女,2:未知)
     */
    private String sex;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 帐号状态(ON:正常,OFF:停用)
     */
    private String status;

    /**
     * 部门ID
     */
    private Integer deptId;

    /**
     * 用户备注
     */
    private String userRemark;

    /**
     * 备注
     */
    private String remark;
}
