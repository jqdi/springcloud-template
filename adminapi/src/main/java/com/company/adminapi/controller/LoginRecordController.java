package com.company.adminapi.controller;

import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.adminapi.annotation.OperationLog;
import com.company.adminapi.annotation.RequirePermissions;
import com.company.adminapi.controller.converter.UserIdNicknameConverter;
import com.company.adminapi.converter.annotation.RespConverter;
import com.company.adminapi.easyexcel.ExcelUtil;
import com.company.adminapi.enums.OperationLogEnum.BusinessType;
import com.company.adminapi.excel.LoginRecordExcel;
import com.company.adminapi.feign.client.LoginRecordFeign;
import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.user.api.response.LoginRecordResp;

@Validated
@RestController
@RequestMapping("/loginRecord")
public class LoginRecordController {

	@Autowired
	private LoginRecordFeign loginRecordFeign;

	@RespConverter(field = "userId", dataSource = UserIdNicknameConverter.class)
	@RequirePermissions("system:sysLogininfo:query")
	@GetMapping("/page")
	public PageResp<LoginRecordResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, Integer userId, String loginTimeStart, String loginTimeEnd, String username, String device, String platform, String operator, String version, String deviceid, String channel, String ip, String address, String source, String lang, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		return loginRecordFeign.page(current, size, userId, loginTimeStart, loginTimeEnd, username, device, platform, operator, version, deviceid, channel, ip, address, source, lang, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
	}

	@RequirePermissions("system:sysLogininfo:query")
	@GetMapping("/query")
	public LoginRecordResp query(@NotNull Integer id) {
		return loginRecordFeign.query(id);
	}

	@OperationLog(title = "用户登录记录导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
	@RequirePermissions("system:sysLogininfo:export")
	@GetMapping("/export")
	public void export(HttpServletResponse response, Integer userId, String loginTimeStart, String loginTimeEnd, String username, String device, String platform, String operator, String version, String deviceid, String channel, String ip, String address, String source, String lang, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		List<LoginRecordResp> listResp = loginRecordFeign.list(userId, loginTimeStart, loginTimeEnd, username, device, platform, operator, version, deviceid, channel, ip, address, source, lang, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
		List<LoginRecordExcel> excelList = PropertyUtils.copyArrayProperties(listResp, LoginRecordExcel.class);
		ExcelUtil.write2httpResponse(response, "用户登录记录", LoginRecordExcel.class, excelList);
	}

}
