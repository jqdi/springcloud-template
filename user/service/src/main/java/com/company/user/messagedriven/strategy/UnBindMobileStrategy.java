package com.company.user.messagedriven.strategy;

import java.util.Map;

import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.framework.messagedriven.BaseStrategy;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.mapper.user.UserInfoMapper;

/**
 * 解绑手机号
 */
@Component(StrategyConstants.UNBINDMOBILE_STRATEGY)
public class UnBindMobileStrategy implements BaseStrategy<Map<String, Object>> {

	@Autowired
	private UserInfoMapper userInfoMapper;

	@Override
	public void doStrategy(Map<String, Object> params) {
		String identityTypeCode = MapUtils.getString(params, "identityType");
		UserOauthEnum.IdentityType identityType = UserOauthEnum.IdentityType.of(identityTypeCode);
		if (identityType != UserOauthEnum.IdentityType.MOBILE) {
			return;
		}

        Integer userId = MapUtils.getInteger(params, "userId");
        String mobile = MapUtils.getString(params, "identifier");
	}
}
