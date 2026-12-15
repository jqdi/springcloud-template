package com.company.user.messagedriven.strategy;

import java.time.LocalDateTime;
import java.util.Map;

import com.company.user.entity.UserPassword;
import com.company.user.service.UserPasswordService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.framework.messagedriven.BaseStrategy;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;

/**
 * 增加过期后登录次数
 */
@Component(StrategyConstants.INCR_EXPIRELOGINTIMES_STRATEGY)
public class IncrExpireLoginTimesStrategy implements BaseStrategy<Map<String, Object>> {

	@Autowired
	private UserPasswordService userPasswordService;

	@Override
	public void doStrategy(Map<String, Object> params) {
		Integer userId = MapUtils.getInteger(params, "userId");

		UserPassword userPassword = userPasswordService.getLastByUserId(userId);
		if (userPassword == null) {
			// 密码未配置
			return;
		}

		LocalDateTime loginTime = LocalDateTimeUtil.parse(MapUtils.getString(params, "loginTime"),
				DatePattern.NORM_DATETIME_FORMATTER);
		if (userPassword.getExpireTime().compareTo(loginTime) > 0) {// 未过期
			return;
		}

		// 增加登录次数
        userPasswordService.incrExpireLoginTimes(userPassword.getId());
	}
}
