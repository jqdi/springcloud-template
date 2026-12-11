package com.company.user.controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.framework.context.HeaderContextUtil;
import com.company.framework.lock.LockClient;
import com.company.framework.messagedriven.MessageSender;
import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.framework.util.PropertyUtils;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.interfaces.UserInfoApi;
import com.company.user.api.request.UserInfoReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.entity.UserClient;
import com.company.user.entity.UserInfo;
import com.company.user.entity.UserOauth;
import com.company.user.mapper.user.UserClientMapper;
import com.company.user.mapper.user.UserOauthMapper;
import com.company.user.service.UserInfoService;
import com.google.common.collect.Maps;

@RestController
@RequestMapping("/userinfo")
public class UserInfoController implements UserInfoApi {

    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private UserOauthMapper userOauthMapper;
    @Autowired
    private UserClientMapper userClientMapper;
    @Autowired
    private MessageSender messageSender;
    @Autowired
    private LockClient lockClient;

    @Value("${newuser.default.nickname:}")
    private String defaultNickname;
    @Value("${newuser.default.avatar:}")
    private String defaultAvatar;

    /**
     * <pre>
     * 1.如果账号存在，直接返回已绑定的用户ID
     * 2.如果账号不存在，新增用户并绑定账号，返回新增用户ID
     * </pre>
     */
    @Override
    public UserInfoResp findOrCreateUser(@RequestBody @Valid UserInfoReq userInfoReq) {
        Integer userId = userInfoService.findOrCreateUser(userInfoReq.getClientType(), userInfoReq.getIdentityType(),
            userInfoReq.getIdentifier(), userInfoReq.getCertificate(), userInfoReq.getNickname(), userInfoReq.getAvatar());
        UserInfo userInfo = userInfoService.getById(userId);
        return new UserInfoResp().setId(userId).setNickname(userInfo.getNickname());
    }

    @Override
    public UserInfoResp getById(Integer id) {
//        UserInfo userInfo = userInfoService.getById(id);
        UserInfo userInfo = userInfoService.selectByIdCache(id);
        return PropertyUtils.copyProperties(userInfo, UserInfoResp.class);
    }

    @Override
    public Map<Integer, String> mapNicknameById(@RequestBody Collection<Integer> idList) {
        List<UserInfo> userInfoList = userInfoService.listByIds(idList);
        Map<Integer, String> idNicknameMap = userInfoList.stream().collect(Collectors.toMap(UserInfo::getId, UserInfo::getNickname));
        return idNicknameMap;
    }
}