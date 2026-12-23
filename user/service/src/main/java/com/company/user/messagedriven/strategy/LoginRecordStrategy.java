package com.company.user.messagedriven.strategy;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.framework.constant.HeaderConstants;
import com.company.framework.messagedriven.BaseStrategy;
import com.company.user.entity.LoginRecord;
import com.company.user.service.LoginRecordService;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;

/**
 * 记录登录日志
 */
@Component(StrategyConstants.LOGINRECORD_STRATEGY)
public class LoginRecordStrategy implements BaseStrategy<Map<String, Object>> {

	@Autowired
	private LoginRecordService loginRecordService;

//	@Autowired
//	private LocationFeign locationFeign;

	@Override
	public void doStrategy(Map<String, Object> params) {
		String device = MapUtils.getString(params, "device");
		Integer userId = MapUtils.getInteger(params, "userId");
        String clientType = MapUtils.getString(params, "clientType");
		String username = MapUtils.getString(params, "username");
		String loginTimeStr = MapUtils.getString(params, "loginTime");
		if (StringUtils.isBlank(loginTimeStr)) {
			loginTimeStr = MapUtils.getString(params, "time");
		}
		LocalDateTime loginTime = LocalDateTimeUtil.parse(loginTimeStr, DatePattern.NORM_DATETIME_FORMATTER);

		@SuppressWarnings("unchecked")
		Map<String, String> httpContextHeader = (Map<String, String>) MapUtils.getMap(params, "httpContextHeader");
		String platform = null;
		String operator = null;
		String version = null;
		String deviceid = null;
		String channel = null;
		String requestip = null;
		String source = null;
		String language = null;
		if (httpContextHeader != null) {
			platform = httpContextHeader.get(HeaderConstants.HEADER_PLATFORM);
			operator = httpContextHeader.get(HeaderConstants.HEADER_OPERATOR);
			version = httpContextHeader.get(HeaderConstants.HEADER_VERSION);
			deviceid = httpContextHeader.get(HeaderConstants.HEADER_DEVICEID);
			channel = httpContextHeader.get(HeaderConstants.HEADER_CHANNEL);
			requestip = httpContextHeader.get(HeaderConstants.HEADER_REQUESTIP);
			source = httpContextHeader.get(HeaderConstants.HEADER_SOURCE);
			language = httpContextHeader.get(HeaderConstants.ACCEPT_LANGUAGE);
		}

		LoginRecord loginRecord = new LoginRecord();
		loginRecord.setUserId(userId);
        loginRecord.setClientType(clientType);
		loginRecord.setLoginTime(loginTime);
		loginRecord.setUsername(username);
		loginRecord.setDevice(device);

		loginRecord.setPlatform(platform);
		loginRecord.setOperator(operator);
		loginRecord.setVersion(version);
		loginRecord.setDeviceid(deviceid);
		loginRecord.setChannel(channel);
		loginRecord.setIp(requestip);

//		LocationResp result = locationFeign.getByIp(requestip);
//		loginRecord.setAddress(result.getAddress());

		loginRecord.setAddress("query by requestip");

		loginRecord.setSource(source);
		loginRecord.setLang(language);
		loginRecordService.save(loginRecord);
	}
}
