package com.company.user.controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.company.framework.util.PropertyUtils;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.interfaces.UserInfoApi;
import com.company.user.api.request.AssignUserReq;
import com.company.user.api.request.RegisterUserReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.entity.UserInfo;
import com.company.user.service.UserInfoService;

@RestController
@RequestMapping("/userinfo")
public class UserInfoController implements UserInfoApi {

    @Autowired
    private UserInfoService userInfoService;

    /**
     * 注册用户（一般用于C端用户注册）
     */
    @Override
    public UserInfoResp registerUser(@RequestBody @Valid RegisterUserReq registerUserReq) {
        UserClientEnum.ClientType clientType = registerUserReq.getClientType();
        UserOauthEnum.IdentityType identityType = registerUserReq.getIdentityType();
        String identifier = registerUserReq.getIdentifier();
        String nickname = registerUserReq.getNickname();
        String avatar = registerUserReq.getAvatar();

        Integer userId = userInfoService.registerUser(clientType, identityType, identifier, nickname, avatar);
        UserInfo userInfo = userInfoService.getById(userId);
        return new UserInfoResp().setId(userId).setNickname(userInfo.getNickname());
    }

    /**
     * 分配用户（一般用于运营后台）
     */
    @Override
    public Integer assignUser(@RequestBody @Valid AssignUserReq assignUserReq) {
        UserClientEnum.ClientType clientType = assignUserReq.getClientType();
        String mobile = assignUserReq.getMobile();
        String email = assignUserReq.getEmail();
        String username = assignUserReq.getUsername();

        return userInfoService.assignUser(clientType, mobile, email, username);
    }

    /**
     * 判断用户是否存在指定客户端类型
     */
    @Override
    public Boolean clientTypeExistByUser(@NotNull Integer userId, @NotNull UserClientEnum.ClientType clientType) {
        return userInfoService.clientTypeExistByUser(userId, clientType);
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