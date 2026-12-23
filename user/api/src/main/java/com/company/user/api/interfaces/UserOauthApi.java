package com.company.user.api.interfaces;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.request.UnBindOauthReq;
import com.company.user.api.request.UserOauthReq;
import com.company.user.api.response.UserOauthResp;

public interface UserOauthApi {

    @RequestMapping("/bindOauth")
    Boolean bindOauth(@RequestBody UserOauthReq userInfoReq);

    @RequestMapping("/unBindOauth")
    Boolean unBindOauth(@RequestBody UnBindOauthReq unBindOauthReq);

    @RequestMapping("/selectOauth")
    UserOauthResp selectOauth(@RequestParam("identityType") UserOauthEnum.IdentityType identityType,
        @RequestParam("identifier") String identifier);

    @RequestMapping("/selectIdentifier")
    Map<String, String> selectIdentifier(@RequestParam("userId") Integer userId,
        @RequestParam("identityType") UserOauthEnum.IdentityType identityType);

    @RequestMapping("/selectCertificate")
    Map<String, String> selectCertificate(@RequestParam("userId") Integer userId,
        @RequestParam("identityType") UserOauthEnum.IdentityType identityType);

    @RequestMapping("/listByUserIds")
    List<UserOauthResp> listByUserIds(@RequestParam("userIds") Collection<Integer> userIds);
}