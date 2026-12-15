package com.company.adminapi.easylogin.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.adminapi.feign.client.UserOauthFeign;
import com.company.framework.globalresponse.ExceptionUtil;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.response.UserOauthResp;

import io.github.jqdi.easylogin.core.repository.OauthRepository;

@Component
public class MysqlOauthRepository implements OauthRepository {

	@Autowired
	private UserInfoFeign userInfoFeign;
	@Autowired
	private UserOauthFeign userOauthFeign;

	@Override
	public String getUserId(String identityType, String identifier) {
        UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.valueOf(identityType), identifier);
		if (userOauthResp == null) {
			ExceptionUtil.throwException("账号不存在");
		}
        Integer userId = userOauthResp.getUserId();
        Boolean exists = userInfoFeign.clientTypeExistByUser(userId, UserClientEnum.ClientType.MANAGE);
        if (!exists) {
            ExceptionUtil.throwException("账号不存在");
        }
		return String.valueOf(userId);
	}

	@Override
	public void bindOauth(String userId, String identityType, String identifier, String certificate) {
		throw new UnsupportedOperationException();
	}

	@Override
	public String registerUser(String identityType, String identifier, String nickname, String avatar) {
		throw new UnsupportedOperationException();
	}
}