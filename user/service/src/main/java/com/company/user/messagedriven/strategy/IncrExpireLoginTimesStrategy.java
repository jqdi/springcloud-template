package com.company.user.messagedriven.strategy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.framework.messagedriven.BaseStrategy;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.entity.UserPassword;
import com.company.user.service.UserPasswordService;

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
        String clientTypeStr = MapUtils.getString(params, "clientType");
        UserClientEnum.ClientType clientType = UserClientEnum.ClientType.of(clientTypeStr);
        if (clientType != UserClientEnum.ClientType.MANAGE) {
            // 只处理密码记录在UserPassword中的情况，目前仅管理端登录会过期
            return;
        }
        Integer userId = MapUtils.getInteger(params, "userId");

		UserPassword userPassword = userPasswordService.getLastByUserId(userId);
		if (userPassword == null) {
			// 密码未配置
			return;
		}

        String timeStr = MapUtils.getString(params, "time");
        LocalDateTime time = LocalDateTimeUtil.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		if (userPassword.getExpireTime().isAfter(time)) {
            // 未过期
			return;
		}

		// 增加登录次数
        userPasswordService.incrExpireLoginTimes(userPassword.getId());
	}
}
