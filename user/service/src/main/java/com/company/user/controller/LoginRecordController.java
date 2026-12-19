package com.company.user.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.user.api.interfaces.LoginRecordApi;
import com.company.user.api.response.LoginRecordResp;
import com.company.user.entity.LoginRecord;
import com.company.user.service.LoginRecordService;

@RestController
@RequestMapping("/loginRecord")
public class LoginRecordController implements LoginRecordApi {

	@Autowired
	private LoginRecordService loginRecordService;

	private QueryWrapper<LoginRecord> toQueryWrapper(Integer userId, String loginTimeStart, String loginTimeEnd, String username, String device, String platform, String operator, String version, String deviceid, String channel, String ip, String address, String source, String lang, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<LoginRecord> queryWrapper = new QueryWrapper<>();
		if (userId != null) {
			queryWrapper.eq("user_id", userId);
		}
		if (StringUtils.isNotBlank(loginTimeStart)) {
			queryWrapper.ge("login_time", loginTimeStart + " 00:00:00");
		}
		if (StringUtils.isNotBlank(loginTimeEnd)) {
			queryWrapper.le("login_time", loginTimeEnd + " 23:59:59");
		}
		if (StringUtils.isNotBlank(username)) {
			queryWrapper.like("username", username);
		}
		if (StringUtils.isNotBlank(device)) {
			queryWrapper.like("device", device);
		}
		if (StringUtils.isNotBlank(platform)) {
			queryWrapper.like("platform", platform);
		}
		if (StringUtils.isNotBlank(operator)) {
			queryWrapper.like("operator", operator);
		}
		if (StringUtils.isNotBlank(version)) {
			queryWrapper.like("version", version);
		}
		if (StringUtils.isNotBlank(deviceid)) {
			queryWrapper.like("deviceid", deviceid);
		}
		if (StringUtils.isNotBlank(channel)) {
			queryWrapper.like("channel", channel);
		}
		if (StringUtils.isNotBlank(ip)) {
			queryWrapper.like("ip", ip);
		}
		if (StringUtils.isNotBlank(address)) {
			queryWrapper.like("address", address);
		}
		if (StringUtils.isNotBlank(source)) {
			queryWrapper.like("source", source);
		}
		if (StringUtils.isNotBlank(lang)) {
			queryWrapper.like("lang", lang);
		}
		if (StringUtils.isNotBlank(createTimeStart)) {
			queryWrapper.ge("create_time", createTimeStart + " 00:00:00");
		}
		if (StringUtils.isNotBlank(createTimeEnd)) {
			queryWrapper.le("create_time", createTimeEnd + " 23:59:59");
		}
		if (StringUtils.isNotBlank(updateTimeStart)) {
			queryWrapper.ge("update_time", updateTimeStart + " 00:00:00");
		}
		if (StringUtils.isNotBlank(updateTimeEnd)) {
			queryWrapper.le("update_time", updateTimeEnd + " 23:59:59");
		}
		return queryWrapper;
	}

	@Override
	public PageResp<LoginRecordResp> page(Long current, Long size, Integer userId, String loginTimeStart, String loginTimeEnd, String username, String device, String platform, String operator, String version, String deviceid, String channel, String ip, String address, String source, String lang, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<LoginRecord> queryWrapper = toQueryWrapper(userId, loginTimeStart, loginTimeEnd, username, device, platform, operator, version, deviceid, channel, ip, address, source, lang, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		long count = loginRecordService.count(queryWrapper);
		if (count == 0) {
			return PageResp.of(count, java.util.Collections.emptyList());
		}

		queryWrapper.orderByDesc("id");
		List<LoginRecord> list = loginRecordService.list(PageDTO.of(current, size), queryWrapper);

		List<LoginRecordResp> respList = PropertyUtils.copyArrayProperties(list, LoginRecordResp.class);
		return PageResp.of(count, respList);
	}

	@Override
	public List<LoginRecordResp> list(Integer userId, String loginTimeStart, String loginTimeEnd, String username, String device, String platform, String operator, String version, String deviceid, String channel, String ip, String address, String source, String lang, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<LoginRecord> queryWrapper = toQueryWrapper(userId, loginTimeStart, loginTimeEnd, username, device, platform, operator, version, deviceid, channel, ip, address, source, lang, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		queryWrapper.orderByDesc("id");
		List<LoginRecord> list = loginRecordService.list(queryWrapper);

		List<LoginRecordResp> respList = PropertyUtils.copyArrayProperties(list, LoginRecordResp.class);
		return respList;
	}

	@Override
	public LoginRecordResp query(Integer id) {
		LoginRecord loginRecord = loginRecordService.getById(id);
		LoginRecordResp loginRecordResp = PropertyUtils.copyProperties(loginRecord, LoginRecordResp.class);
		return loginRecordResp;
	}
}
