package com.company.user.controller;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.company.user.api.request.UnBindOauthReq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.framework.util.PropertyUtils;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.interfaces.UserOauthApi;
import com.company.user.api.request.UserOauthReq;
import com.company.user.api.response.UserOauthResp;
import com.company.user.entity.UserOauth;
import com.company.user.service.UserOauthService;

@RestController
@RequestMapping("/useroauth")
public class UserOauthController implements UserOauthApi {

	@Autowired
	private UserOauthService userOauthService;

    @Override
    public Boolean bindOauth(@RequestBody @Valid UserOauthReq userInfoReq) {
        return userOauthService.bindOauth(userInfoReq.getUserId(), userInfoReq.getIdentityType(), userInfoReq.getIdentifier(),
                userInfoReq.getCertificate());
    }

    @Override
    public Boolean unBindOauth(@RequestBody @Valid UnBindOauthReq unBindOauthReq) {
        return userOauthService.unBindOauth(unBindOauthReq.getUserId(), unBindOauthReq.getIdentityType());
    }

	@Override
	public UserOauthResp selectOauth(UserOauthEnum.IdentityType identityType, String identifier) {
		UserOauth userOauth = userOauthService.selectByIdentityTypeIdentifier(identityType, identifier);
		return PropertyUtils.copyProperties(userOauth, UserOauthResp.class);
	}

	@Override
	public Map<String, String> selectIdentifier(Integer userId, UserOauthEnum.IdentityType identityType) {
		UserOauth userOauth = userOauthService.selectByUserIdIdentityType(userId, identityType);
		if (userOauth == null) {
			return Collections.emptyMap();
		}
        return Collections.singletonMap("value", userOauth.getIdentifier());
	}

	@Override
	public Map<String, String> selectCertificate(Integer userId, UserOauthEnum.IdentityType identityType) {
		UserOauth userOauth = userOauthService.selectByUserIdIdentityType(userId, identityType);
		if (userOauth == null) {
			return Collections.emptyMap();
		}
        return Collections.singletonMap("value", userOauth.getCertificate());
	}

    @Override
    public List<UserOauthResp> listByUserIds(Collection<Integer> userIds) {
        List<UserOauth> userOauthList = userOauthService.listByUserIds(userIds);
        return PropertyUtils.copyArrayProperties(userOauthList, UserOauthResp.class);
    }
}
