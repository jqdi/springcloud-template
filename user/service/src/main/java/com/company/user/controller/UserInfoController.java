package com.company.user.controller;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.company.user.api.request.UpdateNicknameAvatarReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.company.common.response.PageResp;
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

    private QueryWrapper<UserInfo> toQueryWrapper(Collection<Integer> userIds, String nickname, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
        QueryWrapper<UserInfo> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(nickname)) {
            queryWrapper.like("nickname", nickname);
        }
        if (userIds != null) {
            if (userIds.isEmpty()) {
                queryWrapper.apply("1 = 0");
            } else {
                queryWrapper.in("id", userIds);
            }
        }
        if (StringUtils.isNotBlank(createTimeStart)) {
            queryWrapper.ge("create_time", createTimeStart + " 00:00:00");
        }
        if (StringUtils.isNotBlank(createTimeEnd)) {
            queryWrapper.le("create_time", createTimeEnd + " 23:59:59");
        }
        if (StringUtils.isNotBlank(updateTimeStart)) {
            queryWrapper.ge("update_time", updateTimeStart + " 00:00:00");
        }
        if (StringUtils.isNotBlank(updateTimeEnd)) {
            queryWrapper.le("update_time", updateTimeEnd + " 23:59:59");
        }
        return queryWrapper;
    }

    @Override
    public PageResp<UserInfoResp> page(Long current, Long size, Collection<Integer> userIds, String nickname, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
        if (userIds != null && userIds.isEmpty()) {
            return PageResp.empty();
        }
        QueryWrapper<UserInfo> queryWrapper = toQueryWrapper(userIds, nickname, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

        long count = userInfoService.count(queryWrapper);

        queryWrapper.orderByDesc("id");
        List<UserInfo> list = userInfoService.list(PageDTO.of(current, size), queryWrapper);

        List<UserInfoResp> respList = PropertyUtils.copyArrayProperties(list, UserInfoResp.class);
        return PageResp.of(count, respList);
    }

    @Override
    public List<UserInfoResp> list(Collection<Integer> userIds, String nickname, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
        if (userIds != null && userIds.isEmpty()) {
            return Collections.emptyList();
        }
        QueryWrapper<UserInfo> queryWrapper = toQueryWrapper(userIds, nickname, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

        queryWrapper.orderByDesc("id");
        List<UserInfo> list = userInfoService.list(queryWrapper);

        List<UserInfoResp> respList = PropertyUtils.copyArrayProperties(list, UserInfoResp.class);
        return respList;
    }

    @Override
    public UserInfoResp query(Integer id) {
        UserInfo userInfo = userInfoService.getById(id);
        return PropertyUtils.copyProperties(userInfo, UserInfoResp.class);
    }
    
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

    @Override
    public Boolean updateNicknameAvatar(@RequestBody @Valid UpdateNicknameAvatarReq updateNicknameAvatarReq) {
        UserInfo userInfo = new UserInfo();
        userInfo.setId(updateNicknameAvatarReq.getUserId());
        userInfo.setNickname(updateNicknameAvatarReq.getNickname());
        userInfo.setAvatar(updateNicknameAvatarReq.getAvatar());
        return userInfoService.updateById(userInfo);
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
        if (idList == null || idList.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserInfo> userInfoList = userInfoService.listByIds(idList);
        return userInfoList.stream().filter(v -> v.getId() != null && v.getNickname() != null)
            .collect(Collectors.toMap(UserInfo::getId, UserInfo::getNickname, (a, b) -> b));
    }
}