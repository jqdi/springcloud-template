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
import com.company.adminapi.excel.SysOperLogExcel;
import com.company.adminapi.feign.client.SysOperLogFeign;
import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.response.SysOperLogResp;

@Validated
@RestController
@RequestMapping("/sysOperLog")
public class SysOperLogController {

	@Autowired
	private SysOperLogFeign sysOperLogFeign;

	@RespConverter(field = "userId", dataSource = UserIdNicknameConverter.class)
	@RequirePermissions("system:sysOperLog:query")
	@GetMapping("/page")
	public PageResp<SysOperLogResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, Integer userId, String title, Integer businessType, String method, String requestMethod, String operUrl, String operIp, String operLocation, String operParam, String jsonResult, Integer status, String errorMsg, Integer costTime, String operTimeStart, String operTimeEnd, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		return sysOperLogFeign.page(current, size, userId, title, businessType, method, requestMethod, operUrl, operIp, operLocation, operParam, jsonResult, status, errorMsg, costTime, operTimeStart, operTimeEnd, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
	}

	@RequirePermissions("system:sysOperLog:query")
	@GetMapping("/query")
	public SysOperLogResp query(@NotNull Integer id) {
		return sysOperLogFeign.query(id);
	}

	@OperationLog(title = "操作日志记录导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
	@RequirePermissions("system:sysOperLog:export")
	@GetMapping("/export")
	public void export(HttpServletResponse response, Integer userId, String title, Integer businessType, String method, String requestMethod, String operUrl, String operIp, String operLocation, String operParam, String jsonResult, Integer status, String errorMsg, Integer costTime, String operTimeStart, String operTimeEnd, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		List<SysOperLogResp> listResp = sysOperLogFeign.list(userId, title, businessType, method, requestMethod, operUrl, operIp, operLocation, operParam, jsonResult, status, errorMsg, costTime, operTimeStart, operTimeEnd, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
		List<SysOperLogExcel> excelList = PropertyUtils.copyArrayProperties(listResp, SysOperLogExcel.class);
		ExcelUtil.write2httpResponse(response, "操作日志记录", SysOperLogExcel.class, excelList);
	}

}
