package com.company.adminapi.controller;

import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.adminapi.feign.client.UserOauthFeign;
import com.company.adminapi.feign.client.UserPasswordFeign;
import com.company.adminapi.req.AssignUserReq;
import com.company.adminapi.util.PassWordUtil;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.request.SaveNewPasswordReq;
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
import com.company.common.response.PageResp;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.request.SysUserReq;
import com.company.system.api.response.SysUserInfoResp;
import com.company.system.api.response.SysUserResp;
import com.company.token.accesscontrol.annotation.RequireLogin;

@RequireLogin
@RestController
@RequestMapping("/sysUser")
public class SysUserController {

    @Autowired
    private SysUserFeign sysUserFeign;
    @Autowired
    private UserInfoFeign userInfoFeign;
    @Autowired
    private UserOauthFeign userOauthFeign;
    @Autowired
    private UserPasswordFeign userPasswordFeign;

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

    @OperationLog(title = "用户信息保存", businessType = BusinessType.INSERT)
    @RequirePermissions("system:sysUser:save")
    @PostMapping("/save")
    public Boolean save(@RequestBody AssignUserReq assignUserReq) {
        // 按需校验参数
        com.company.user.api.request.AssignUserReq assignUser = new com.company.user.api.request.AssignUserReq();
        assignUser.setClientType(UserClientEnum.ClientType.MANAGE);
        assignUser.setMobile(assignUserReq.getMobile());
        assignUser.setEmail(assignUserReq.getEmail());
        assignUser.setUsername(assignUserReq.getUsername());
        Integer userId = userInfoFeign.assignUser(assignUser);

        // 账号与密码解耦，单独处理
        // tips: 防密码泄漏，可以随机生成一个高复杂度的密码，通过短信、邮件方式触达用户

        /*
        // 密码永久的，可以记录到userOauth（二选一）
        UserOauthReq userOauthReq = new UserOauthReq();
        userOauthReq.setUserId(userId);
        userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
        userOauthReq.setIdentifier(String.valueOf(userId));
        userOauthReq.setCertificate(PassWordUtil.md5(assignUserReq.getPassword()));
        userOauthFeign.bindOauth(userOauthReq);
        */

        // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
        SaveNewPasswordReq req = new SaveNewPasswordReq();
        req.setUserId(userId);
        req.setPassword(PassWordUtil.md5(assignUserReq.getPassword()));
        userPasswordFeign.saveNewPassword(req);

        return true;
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
