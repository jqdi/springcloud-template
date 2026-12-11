package com.company.user.service;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.globalresponse.ExceptionUtil;
import com.company.framework.lock.LockClient;
import com.company.framework.messagedriven.MessageSender;
import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.framework.util.RegexUtil;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.constant.Constants;
import com.company.user.entity.UserClient;
import com.company.user.entity.UserInfo;
import com.company.user.entity.UserOauth;
import com.company.user.mapper.user.UserClientMapper;
import com.company.user.mapper.user.UserInfoMapper;
import com.company.user.mapper.user.UserOauthMapper;
import com.google.common.collect.Maps;

import cn.hutool.core.util.StrUtil;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UserInfoService extends ServiceImpl<UserInfoMapper, UserInfo> implements IService<UserInfo> {

    @Autowired
    private UserInfoMapper userInfoMapper;
    @Autowired
    private UserOauthMapper userOauthMapper;
    @Autowired
    private UserOauthService userOauthService;
    @Autowired
    private UserClientMapper userClientMapper;
    @Autowired
    private UserPasswordService userPasswordService;

    @Autowired
    private MessageSender messageSender;
    @Autowired
    private LockClient lockClient;

    @Value("${newuser.default.nickname:}")
    private String defaultNickname;
    @Value("${newuser.default.avatar:}")
    private String defaultAvatar;

    public Integer findOrCreateUser(UserClientEnum.ClientType clientType, UserOauthEnum.IdentityType identityType,
        String identifier) {
        return findOrCreateUser(clientType, identityType, identifier, null, null, null);
    }

    /**
     * 绑定用户（一般用于C端注册）
     * 
     * <pre>
     * 1.如果账号存在，直接返回已绑定的用户ID
     * 2.如果账号不存在，新增用户并绑定账号，返回新增用户ID
     * </pre>
     */
    public Integer findOrCreateUser(UserClientEnum.ClientType clientType, UserOauthEnum.IdentityType identityType,
        String identifier, String certificate, String nickname, String avatar) {
        Integer userId = initUserBindClient(clientType, identityType, identifier);
        if (!StrUtil.isAllBlank(nickname, avatar)) {
            UserInfo userInfo4Update =
                    new UserInfo().setId(userId).setNickname(Optional.ofNullable(nickname).orElse(defaultNickname))
                            .setAvatar(Optional.ofNullable(avatar).orElse(defaultAvatar));
            userInfoMapper.updateById(userInfo4Update);
        }
        return userId;
    }

    @Transactional
    public Integer initUserBindClient(UserClientEnum.ClientType clientType, UserOauthEnum.IdentityType identityType,
                                    String identifier) {
        Integer userId = initUser(identityType, identifier);
        UserClient userClient = userClientMapper.selectByUserIdClientType(userId, clientType);
        if (userClient == null) {
            userClientMapper.insert(new UserClient().setUserId(userId).setClientType(clientType.getCode()));

            // 发布绑定新客户端事件（可理解为单客户端注册事件）
            Map<String, Object> params = Maps.newHashMap();
            params.put("userId", userId);
            params.put("clientType", clientType.getCode());
            params.put("httpContextHeader", HeaderContextUtil.httpContextHeader());
            messageSender.sendBroadcastMessage(params, BroadcastConstants.USER_BIND_CLIENT.EXCHANGE);
        }
        return userId;
    }

    /**
     * 初始化用户
     * 
     * <pre>
     * 1.如果账号存在，直接返回已绑定的用户ID
     * 2.如果账号不存在，新增用户并绑定账号，返回新增用户ID
     * </pre>
     */
    private Integer initUser(UserOauthEnum.IdentityType identityType, String identifier) {
        UserOauth userOauth = userOauthMapper.selectByIdentityTypeIdentifier(identityType, identifier);
        if (userOauth != null) {
            return userOauth.getUserId();
        }

        String key = String.format("lock:create_user:%s", identifier);
        return lockClient.doInLock(key, () -> {
            UserOauth userOauth2 = userOauthMapper.selectByIdentityTypeIdentifier(identityType, identifier);
            if (userOauth2 != null) {
                return userOauth2.getUserId();
            }

            UserInfo userInfo = new UserInfo();
            userInfoMapper.insert(userInfo);

            userOauthService.bindOauth(userInfo.getId(), identityType, identifier, null);

            // 发布用户创建事件
            Map<String, Object> params = Maps.newHashMap();
            params.put("userId", userInfo.getId());
            params.put("identityType", identityType.getCode());
            params.put("identifier", identifier);
            params.put("nickname", userInfo.getNickname());
            params.put("avatar", userInfo.getAvatar());
            params.put("httpContextHeader", HeaderContextUtil.httpContextHeader());
            messageSender.sendBroadcastMessage(params, BroadcastConstants.USER_CREATE.EXCHANGE);

            return userInfo.getId();
        });
    }

    /**
     * 分配用户（一般用于运营后台）
     */
    @Transactional
    public Integer assignUser(String mobile, String email, String username, String password) {
        if (StrUtil.isAllBlank(mobile, email, username)) {
            ExceptionUtil.throwException("手机号、邮箱、用户名不能全为空");
            return null;
        }

        Set<Integer> userIdSet = new HashSet<>();

        UserOauth userOauthMobile = null;
        if (StrUtil.isNotBlank(mobile)) {
            userOauthMobile = userOauthMapper.selectByIdentityTypeIdentifier(UserOauthEnum.IdentityType.MOBILE, mobile);
            if (userOauthMobile != null) {
                userIdSet.add(userOauthMobile.getUserId());
            }
        }

        UserOauth userOauthEmail = null;
        if (StrUtil.isNotBlank(email)) {
            userOauthEmail = userOauthMapper.selectByIdentityTypeIdentifier(UserOauthEnum.IdentityType.EMAIL, email);
            if (userOauthEmail != null) {
                userIdSet.add(userOauthEmail.getUserId());
            }
        }

        UserOauth userOauthUsername = null;
        if (StrUtil.isNotBlank(username)) {
            userOauthUsername = userOauthMapper.selectByIdentityTypeIdentifier(UserOauthEnum.IdentityType.USERNAME, username);
            if (userOauthUsername != null) {
                userIdSet.add(userOauthUsername.getUserId());
            }
        }

        // 如果有多个用户ID，那么这多个用户ID必须一致，否则报错
        if (userIdSet.size() > 1) {
            ExceptionUtil.throwException("手机号、邮箱、用户名不匹配");
            return null;
        }

        // 只要有1个能查到用户ID，就使用这个用户ID
        Integer userId = null;
        if (userIdSet.size() == 1) {
            userId = userIdSet.iterator().next();
        }

        // 如果有用户ID，就使用这个用户ID
        if (userId != null) {
            // 判断该用户是否已经有‘管理端’客户端类型
            UserClient userClient = userClientMapper.selectByUserIdClientType(userId, UserClientEnum.ClientType.MANAGE);
            if (userClient != null) {
                ExceptionUtil.throwException("用户已分配");
                return null;
            }
            // 将查不到这个用户ID的信息绑定到该用户ID
            if (StrUtil.isNotBlank(mobile) && userOauthMobile == null) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.MOBILE, mobile, null);
            }
            if (StrUtil.isNotBlank(email) && userOauthEmail == null) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.EMAIL, email, null);
            }
            if (StrUtil.isNotBlank(username) && userOauthUsername == null) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.USERNAME, username, null);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码永久的，可以记录到userOauth（二选一）
                // userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.PASSWORD, String.valueOf(userId), password);

                // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
                userPasswordService.saveNewPassword(userId, password);
            }
            return userId;
        }

        // 需要建新用户
        if (StrUtil.isNotBlank(mobile)) {
            if (!RegexUtil.checkMobile(mobile)) {
                ExceptionUtil.throwException("手机号格式错误");
            }
            userId = initUserBindClient(UserClientEnum.ClientType.MANAGE, UserOauthEnum.IdentityType.MOBILE, mobile);
            if (StrUtil.isNotBlank(email)) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.EMAIL, email, null);
            }
            if (StrUtil.isNotBlank(username)) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.USERNAME, username, null);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码永久的，可以记录到userOauth（二选一）
                // userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.PASSWORD, String.valueOf(userId), password);

                // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
                userPasswordService.saveNewPassword(userId, password);
            }
            return userId;
        }

        if (StrUtil.isNotBlank(email)) {
            if (!RegexUtil.checkEmail(email)) {
                ExceptionUtil.throwException("邮箱格式错误");
            }
            userId = initUserBindClient(UserClientEnum.ClientType.MANAGE, UserOauthEnum.IdentityType.EMAIL, email);
            if (StrUtil.isNotBlank(username)) {
                userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.USERNAME, username, null);
            }
            if (StrUtil.isNotBlank(password)) {
                // 密码永久的，可以记录到userOauth（二选一）
                // userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.PASSWORD, String.valueOf(userId), password);

                // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
                userPasswordService.saveNewPassword(userId, password);
            }
            return userId;
        }

        if (StrUtil.isNotBlank(username)) {
            if (!RegexUtil.checkUsername(username)) {
                ExceptionUtil.throwException("用户名格式错误");
            }
            userId = initUserBindClient(UserClientEnum.ClientType.MANAGE, UserOauthEnum.IdentityType.USERNAME, username);
            if (StrUtil.isNotBlank(password)) {
                // 密码永久的，可以记录到userOauth（二选一）
                // userOauthService.bindOauth(userId, UserOauthEnum.IdentityType.PASSWORD, String.valueOf(userId), password);

                // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
                userPasswordService.saveNewPassword(userId, password);
            }
            return userId;
        }
        // 没有手机号、邮箱、用户名，正常逻辑到不了这里
        return null;
    }

    // @Slave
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
