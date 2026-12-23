package com.company.web.easylogin.repository;

import com.company.framework.globalresponse.ExceptionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.request.RegisterUserReq;
import com.company.user.api.request.UserOauthReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.api.response.UserOauthResp;
import com.company.web.feign.client.UserInfoFeign;
import com.company.web.feign.client.UserOauthFeign;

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
        Boolean exists = userInfoFeign.clientTypeExistByUser(userId, UserClientEnum.ClientType.USER);
        if (!exists) {
            // 找到了用户ID，但是没找到对应客户端类型，也要认为是未注册
            ExceptionUtil.throwException("账号不存在");
        }
        return String.valueOf(userId);
    }

	@Override
	public void bindOauth(String userId, String identityType, String identifier, String certificate) {
		UserOauthReq userInfoReq = new UserOauthReq();
		userInfoReq.setUserId(Integer.valueOf(userId));
		userInfoReq.setIdentityType(UserOauthEnum.IdentityType.of(identityType));
		userInfoReq.setIdentifier(identifier);
		userInfoReq.setCertificate(certificate);
		userOauthFeign.bindOauth(userInfoReq);
	}

	@Override
	public String registerUser(String identityType, String identifier, String nickname, String avatar) {
        RegisterUserReq registerUserReq = new RegisterUserReq();
        registerUserReq.setClientType(UserClientEnum.ClientType.USER);
        registerUserReq.setIdentityType(UserOauthEnum.IdentityType.of(identityType));
        registerUserReq.setIdentifier(identifier);
        registerUserReq.setNickname(nickname);
        registerUserReq.setAvatar(avatar);

        UserInfoResp userInfoResp = userInfoFeign.registerUser(registerUserReq);
        if (userInfoResp == null) {
            return null;
        }
        Integer id = userInfoResp.getId();
        if (id == null) {
            return null;
        }
        return String.valueOf(id);
	}
}