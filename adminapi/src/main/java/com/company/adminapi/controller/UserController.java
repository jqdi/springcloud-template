package com.company.adminapi.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import cn.hutool.core.util.StrUtil;
import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.adminapi.feign.client.UserOauthFeign;
import com.company.adminapi.req.AssignUserReq;
import com.company.framework.globalresponse.ExceptionUtil;
import com.company.framework.util.RegexUtil;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.request.UserInfoReq;
import com.company.user.api.request.UserOauthReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.api.response.UserOauthResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import com.company.adminapi.annotation.OperationLog;
import com.company.adminapi.annotation.RequirePermissions;
import com.company.adminapi.controller.converter.SysUserIdNicknameConverter;
import com.company.adminapi.converter.annotation.RespConverter;
import com.company.adminapi.easyexcel.ExcelUtil;
import com.company.adminapi.enums.OperationLogEnum.BusinessType;
import com.company.adminapi.excel.SysUserExcel;
import com.company.adminapi.feign.client.SysUserFeign;
import com.company.adminapi.feign.client.SysUserPasswordFeign;
import com.company.common.response.PageResp;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.request.SaveNewPasswordReq;
import com.company.system.api.request.SysUserReq;
import com.company.system.api.response.SysUserInfoResp;
import com.company.system.api.response.SysUserResp;
import com.company.token.accesscontrol.annotation.RequireLogin;

@RequireLogin
@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private SysUserFeign sysUserFeign;
	@Autowired
	private UserInfoFeign userInfoFeign;
	@Autowired
	private UserOauthFeign userOauthFeign;
	@Autowired
	private SysUserPasswordFeign sysUserPasswordFeign;

	@RespConverter(field = "createBy", newField = "createByNickname", dataSource = SysUserIdNicknameConverter.class)
	@RespConverter(field = "updateBy", newField = "updateByNickname", dataSource = SysUserIdNicknameConverter.class)
	@RequirePermissions("system:sysUser:query")
	@GetMapping("/page")
	public PageResp<com.company.adminapi.resp.SysUserResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, String account, String nickname, String email, String phonenumber, String sex, String avatar, String status, Integer deptId, String userRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		PageResp<SysUserResp> pageResp = sysUserFeign.page(current, size, account, nickname, email, phonenumber, sex, avatar, status, deptId, userRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
		List<com.company.adminapi.resp.SysUserResp> respList = PropertyUtils.copyArrayProperties(pageResp.getList(), com.company.adminapi.resp.SysUserResp.class);
        return PageResp.of(pageResp.getTotal(), respList);
	}

	@RespConverter(field = "createBy", newField = "createByNickname", dataSource = SysUserIdNicknameConverter.class)
	@RespConverter(field = "updateBy", newField = "updateByNickname", dataSource = SysUserIdNicknameConverter.class)
	@RequirePermissions("system:sysUser:query")
	@GetMapping("/query")
	public com.company.adminapi.resp.SysUserResp query(@NotNull Integer id) {
		SysUserResp sysUserResp = sysUserFeign.query(id);
		com.company.adminapi.resp.SysUserResp resp = PropertyUtils.copyProperties(sysUserResp, com.company.adminapi.resp.SysUserResp.class);
		return resp;
	}

	@OperationLog(title = "分配用户", businessType = BusinessType.INSERT)
	@RequirePermissions("system:sysUser:save")
	@PostMapping("/assignUser")
	public Boolean assignUser(@RequestBody AssignUserReq assignUserReq) {
        String mobile = assignUserReq.getMobile();
        String email = assignUserReq.getEmail();
        String username = assignUserReq.getAccount();
        if(StrUtil.isAllBlank(mobile, email, username)) {
            ExceptionUtil.throwException("手机号、邮箱、用户名不能全为空");
            return false;
        }

        Set<Integer> userIdSet = new HashSet<>();

        UserOauthResp userOauthRespMobile = null;
        if (StrUtil.isNotBlank(mobile)) {
            userOauthRespMobile = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.MOBILE, mobile);
            if (userOauthRespMobile != null) {
                userIdSet.add(userOauthRespMobile.getUserId());
            }
        }

        UserOauthResp userOauthRespEmail = null;
        if (StrUtil.isNotBlank(email)) {
            userOauthRespEmail = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.EMAIL, email);
            if (userOauthRespEmail != null) {
                userIdSet.add(userOauthRespEmail.getUserId());
            }
        }

        UserOauthResp userOauthRespUsername = null;
        if (StrUtil.isNotBlank(username)) {
            userOauthRespUsername = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.USERNAME, username);
            if (userOauthRespUsername != null) {
                userIdSet.add(userOauthRespUsername.getUserId());
            }
        }

        // 如果有多个用户ID，那么这多个用户ID必须一致，否则报错
        if (userIdSet.size() > 1) {
            ExceptionUtil.throwException("手机号、邮箱、用户名不匹配");
            return false;
        }

        // 只要有1个能查到用户ID，就使用这个用户ID
        Integer userId = null;
        if (userIdSet.size() == 1) {
            userId = userIdSet.iterator().next();
        }

        String password = assignUserReq.getPassword();
        // 如果有用户ID，就使用这个用户ID
        if (userId != null) {
            // 判断该用户是否已经有‘管理端’客户端类型
            if (true) {
                ExceptionUtil.throwException("用户已分配");
                return false;
            }
            // 将查不到这个用户ID的信息绑定到该用户ID
            if (StrUtil.isNotBlank(mobile) && userOauthRespMobile == null) {
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.MOBILE);
                userOauthReq.setIdentifier(mobile);
                userOauthFeign.bindOauth(userOauthReq);
            }
            if (StrUtil.isNotBlank(email) && userOauthRespEmail == null) {
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.EMAIL);
                userOauthReq.setIdentifier(email);
                userOauthFeign.bindOauth(userOauthReq);
            }
            if (StrUtil.isNotBlank(username) && userOauthRespUsername == null) {
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.USERNAME);
                userOauthReq.setIdentifier(username);
                userOauthFeign.bindOauth(userOauthReq);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码只有1个，可以记录到userOauth（二选一）
                /*
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
                userOauthReq.setIdentifier(String.valueOf(userId));
                userOauthReq.setCertificate(password);
                userOauthFeign.bindOauth(userOauthReq);
                */

                // 密码会过期，单独设计表存储（二选一）
                SaveNewPasswordReq req = new SaveNewPasswordReq();
                req.setSysUserId(userId);
                req.setPassword(assignUserReq.getPassword());
                sysUserPasswordFeign.saveNewPassword(req);
            }
            return true;
        }

        // 需要建新用户
        if (StrUtil.isNotBlank(mobile)) {
            userId = findOrCreateUserIdByMobile(mobile);
            if (StrUtil.isNotBlank(email)) {
                UserOauthReq userOauthReqEmail = new UserOauthReq();
                userOauthReqEmail.setUserId(userId);
                userOauthReqEmail.setIdentityType(UserOauthEnum.IdentityType.EMAIL);
                userOauthReqEmail.setIdentifier(email);
                userOauthFeign.bindOauth(userOauthReqEmail);
            }
            if (StrUtil.isNotBlank(username)) {
                UserOauthReq userOauthReqUsername = new UserOauthReq();
                userOauthReqUsername.setUserId(userId);
                userOauthReqUsername.setIdentityType(UserOauthEnum.IdentityType.USERNAME);
                userOauthReqUsername.setIdentifier(username);
                userOauthFeign.bindOauth(userOauthReqUsername);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码只有1个，可以记录到userOauth（二选一）
                /*
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
                userOauthReq.setIdentifier(String.valueOf(userId));
                userOauthReq.setCertificate(password);
                userOauthFeign.bindOauth(userOauthReq);
                */

                // 密码会过期，单独设计表存储（二选一）
                SaveNewPasswordReq req = new SaveNewPasswordReq();
                req.setSysUserId(userId);
                req.setPassword(assignUserReq.getPassword());
                sysUserPasswordFeign.saveNewPassword(req);
            }
            return true;
        }

        if (StrUtil.isNotBlank(email)) {
            userId = findOrCreateUserIdByEmail(email);
            if (StrUtil.isNotBlank(username)) {
                UserOauthReq userOauthReqUsername = new UserOauthReq();
                userOauthReqUsername.setUserId(userId);
                userOauthReqUsername.setIdentityType(UserOauthEnum.IdentityType.USERNAME);
                userOauthReqUsername.setIdentifier(username);
                userOauthFeign.bindOauth(userOauthReqUsername);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码只有1个，可以记录到userOauth（二选一）
                /*
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
                userOauthReq.setIdentifier(String.valueOf(userId));
                userOauthReq.setCertificate(password);
                userOauthFeign.bindOauth(userOauthReq);
                */

                // 密码会过期，单独设计表存储（二选一）
                SaveNewPasswordReq req = new SaveNewPasswordReq();
                req.setSysUserId(userId);
                req.setPassword(assignUserReq.getPassword());
                sysUserPasswordFeign.saveNewPassword(req);
            }
            return true;
        }

        if (StrUtil.isNotBlank(username)) {
            userId = findOrCreateUserIdByUsername(username);
            if (StrUtil.isNotBlank(password)) {
                // 密码只有1个，可以记录到userOauth（二选一）
                /*
                UserOauthReq userOauthReq = new UserOauthReq();
                userOauthReq.setUserId(userId);
                userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
                userOauthReq.setIdentifier(String.valueOf(userId));
                userOauthReq.setCertificate(password);
                userOauthFeign.bindOauth(userOauthReq);
                */

                // 密码会过期，单独设计表存储（二选一）
                SaveNewPasswordReq req = new SaveNewPasswordReq();
                req.setSysUserId(userId);
                req.setPassword(assignUserReq.getPassword());
                sysUserPasswordFeign.saveNewPassword(req);
            }
            return true;
        }
        // 没有手机号、邮箱、用户名，正常逻辑到不了这里
		return false;
	}

    private Integer findOrCreateUserIdByMobile(String mobile) {
        if (!RegexUtil.checkMobile(mobile)) {
            ExceptionUtil.throwException("手机号格式错误");
        }
        UserInfoReq userInfoReq = new UserInfoReq();
        userInfoReq.setClientType(UserClientEnum.ClientType.MANAGE);
        userInfoReq.setIdentityType(UserOauthEnum.IdentityType.MOBILE);
        userInfoReq.setIdentifier(mobile);
        UserInfoResp userInfoResp = userInfoFeign.findOrCreateUser(userInfoReq);
        return userInfoResp.getId();
    }

    private Integer findOrCreateUserIdByEmail(String email) {
        if (!RegexUtil.checkEmail(email)) {
            ExceptionUtil.throwException("邮箱格式错误");
        }
        UserInfoReq userInfoReq = new UserInfoReq();
        userInfoReq.setClientType(UserClientEnum.ClientType.MANAGE);
        userInfoReq.setIdentityType(UserOauthEnum.IdentityType.EMAIL);
        userInfoReq.setIdentifier(email);
        UserInfoResp userInfoResp = userInfoFeign.findOrCreateUser(userInfoReq);
        return userInfoResp.getId();
    }

    private Integer findOrCreateUserIdByUsername(String username) {
        if (!RegexUtil.checkUsername(username)) {
            ExceptionUtil.throwException("用户名格式错误");
        }
        UserInfoReq userInfoReq = new UserInfoReq();
        userInfoReq.setClientType(UserClientEnum.ClientType.MANAGE);
        userInfoReq.setIdentityType(UserOauthEnum.IdentityType.USERNAME);
        userInfoReq.setIdentifier(username);
        UserInfoResp userInfoResp = userInfoFeign.findOrCreateUser(userInfoReq);
        return userInfoResp.getId();
    }

    @OperationLog(title = "用户信息更新", businessType = BusinessType.UPDATE)
	@RequirePermissions("system:sysUser:update")
	@PostMapping("/update")
	public Boolean update(@RequestBody SysUserReq sysUserReq) {
		// 账号不可修改
		sysUserReq.setAccount(null);
		return sysUserFeign.update(sysUserReq);
	}

	@OperationLog(title = "用户信息删除", businessType = BusinessType.DELETE)
	@RequirePermissions("system:sysUser:remove")
	@PostMapping("/remove")
	public Boolean remove(List<Integer> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return true;
        }
		return sysUserFeign.remove(idList);
	}

	@OperationLog(title = "用户信息导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
	@RequirePermissions("system:sysUser:export")
	@GetMapping("/export")
	public void export(HttpServletResponse response, String account, String nickname, String email, String phonenumber, String sex, String avatar, String status, Integer deptId, String userRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		List<SysUserResp> listResp = sysUserFeign.list(account, nickname, email, phonenumber, sex, avatar, status, deptId, userRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
		List<SysUserExcel> excelList = PropertyUtils.copyArrayProperties(listResp, SysUserExcel.class);
		ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, excelList);
	}

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
	@GetMapping(value = "/getInfo")
	public SysUserInfoResp getInfo() {
		Integer userId = HeaderContextUtil.currentUserIdInt();
		return sysUserFeign.getInfo(userId);
	}

	/**
	 * 个人中心-获取用户信息
	 *
	 * @return 用户信息
	 */
	@GetMapping(value = "/profile")
	public SysUserInfoResp profile() {
//		Integer userId = HeaderContextUtil.currentUserIdInt();
//		return sysUserFeign.getInfo(userId);
		return null;
	}

	/**
	 * 个人中心-修改用户信息
	 *
	 * @return 用户信息
	 */
	@PostMapping(value = "/updateProfile")
	public SysUserInfoResp updateProfile() {
//		Integer userId = HeaderContextUtil.currentUserIdInt();
//		return sysUserFeign.getInfo(userId);
		return null;
	}

	/**
	 * 个人中心-修改密码
	 *
	 * @return 用户信息
	 */
	@PostMapping(value = "/updatePassword")
	public SysUserInfoResp updatePassword() {
//		Integer userId = HeaderContextUtil.currentUserIdInt();
//		return sysUserFeign.getInfo(userId);
		return null;
	}
}
