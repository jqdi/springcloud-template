package com.company.user.service;

import com.company.framework.context.HeaderContextUtil;
import com.company.framework.lock.LockClient;
import com.company.framework.messagedriven.MessageSender;
import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.request.UserInfoReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.constant.Constants;
import com.company.user.entity.UserClient;
import com.company.user.entity.UserOauth;
import com.company.user.mapper.user.UserClientMapper;
import com.company.user.mapper.user.UserOauthMapper;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.user.entity.UserInfo;
import com.company.user.mapper.user.UserInfoMapper;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.Map;
import java.util.Optional;

@Component
public class UserInfoService extends ServiceImpl<UserInfoMapper, UserInfo> implements IService<UserInfo> {

	@Autowired
	private UserInfoMapper userInfoMapper;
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
    public Integer findOrCreateUser(UserInfoReq userInfoReq) {
        UserClientEnum.ClientType clientType = userInfoReq.getClientType();
        UserOauthEnum.IdentityType identityType = userInfoReq.getIdentityType();
        String identifier = userInfoReq.getIdentifier();

        UserOauth userOauthDB = userOauthMapper.selectByIdentityTypeIdentifier(identityType, identifier);
        if (userOauthDB != null) {
            UserClient userClientDB = userClientMapper.selectByUserIdClientType(userOauthDB.getUserId(), clientType);
            if (userClientDB == null) {
                UserClient userClient = new UserClient().setUserId(userOauthDB.getUserId()).setClientType(clientType.getCode());
                userClientMapper.insert(userClient);
            }
            return userOauthDB.getUserId();
        }

        String key = String.format("lock:register:%s", identifier);
        Integer userId0 = lockClient.doInLock(key, () -> {
            UserOauth userOauth = userOauthMapper.selectByIdentityTypeIdentifier(identityType, identifier);
            if (userOauth != null) {
                return userOauth.getUserId();
            }

            String nickname = Optional.ofNullable(userInfoReq.getNickname()).orElse(defaultNickname);
            String avatar = Optional.ofNullable(userInfoReq.getNickname()).orElse(defaultAvatar);

            UserInfo userInfo = new UserInfo().setNickname(nickname).setAvatar(avatar);
            userInfoMapper.insert(userInfo);

            UserClient userClient = new UserClient().setUserId(userInfo.getId()).setClientType(clientType.getCode());
            userClientMapper.insert(userClient);

//             userOauthMapper.bindOauth(userInfo.getId(), identityType, identifier, userInfoReq.getCertificate());
            userOauth = new UserOauth().setUserId(userInfo.getId()).setIdentityType(identityType.getCode())
                    .setIdentifier(identifier).setCertificate(userInfoReq.getCertificate());
            userOauthMapper.insert(userOauth);
//            if (StringUtils.isNotBlank(userInfoReq.getPassword())) {
//                UserOauth userOauthPassword =
//                    new UserOauth().setUserId(userInfo.getId()).setIdentityType(UserOauthEnum.IdentityType.PASSWORD.getCode())
//                        .setIdentifier(userInfo.getId().toString()).setCertificate(userInfoReq.getPassword());
//                userOauthMapper.insert(userOauthPassword);
//            }

            // 发布注册事件
            Map<String, Object> params = Maps.newHashMap();
            params.put("userId", userInfo.getId());
            params.put("clientType", clientType.getCode());
            params.put("identityType", identityType.getCode());
            params.put("identifier", identifier);
            params.put("nickname", userInfo.getNickname());
            params.put("avatar", userInfo.getAvatar());
            params.put("httpContextHeader", HeaderContextUtil.httpContextHeader());
            messageSender.sendBroadcastMessage(params, BroadcastConstants.USER_REGISTER.EXCHANGE);

            return userInfo.getId();
        });
        return userId0;
    }

//	@Slave
	public UserInfo selectById(Integer id) {
		UserInfo userInfo = userInfoMapper.getById(id);
		System.out.println("userInfo:" + userInfo);
		UserInfo userInfo2 = userInfoMapper.selectById(id);
		System.out.println("userInfo2:" + userInfo2);
		return userInfo;
	}

    @Cacheable(value = Constants.CacheName.USER_INFO, key = "#id")
    public UserInfo selectByIdCache(Integer id) {
        return this.getById(id);
    }

    @CacheEvict(value = Constants.CacheName.USER_INFO, key = "#id")
    public void delByIdCache(Integer id) {}
}
