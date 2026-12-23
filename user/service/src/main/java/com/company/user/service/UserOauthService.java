package com.company.user.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.framework.lock.annotation.Lock;
import com.company.framework.messagedriven.MessageSender;
import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.entity.UserOauth;
import com.company.user.mapper.user.UserOauthMapper;
import com.google.common.collect.Maps;

@Component
public class UserOauthService extends ServiceImpl<UserOauthMapper, UserOauth> implements IService<UserOauth> {

    @Autowired
    private MessageSender messageSender;

    /**
     * 绑定用户认证信息
     * 
     * @param userId
     * @param identityType
     * @param identifier
     * @param certificate
     * @return
     */
    @Lock("'lock:bindOauth:'+#userId")
    public Boolean bindOauth(Integer userId, UserOauthEnum.IdentityType identityType, String identifier, String certificate) {
        // userOauthMapper.bindOauth(userId, identityType, identifier, certificate);
        UserOauth userOauth1 = baseMapper.selectByUserIdIdentityType(userId, identityType);
        UserOauth userOauth2 = baseMapper.selectByIdentityTypeIdentifier(identityType, identifier);
        if (userOauth1 != null && userOauth2 != null && !userOauth1.getUserId().equals(userOauth2.getUserId())) {
            // 绑定失败
            return false;
        }
        if (userOauth1 != null) {
            UserOauth userOauth4Update = new UserOauth().setId(userOauth1.getId()).setCertificate(certificate);
            baseMapper.updateById(userOauth4Update);
            return true;
        }
        if (userOauth2 != null) {
            UserOauth userOauth4Update = new UserOauth().setId(userOauth2.getId()).setCertificate(certificate);
            baseMapper.updateById(userOauth4Update);
            return true;
        }
        UserOauth userOauth = new UserOauth().setUserId(userId).setIdentityType(identityType.getCode()).setIdentifier(identifier)
            .setCertificate(certificate);
        baseMapper.insert(userOauth);

        // 发布绑定新identifier事件
        Map<String, Object> params = Maps.newHashMap();
        params.put("userId", userId);
        params.put("identityType", identityType);
        params.put("identifier", identifier);
        params.put("certificate", certificate);
        messageSender.sendBroadcastMessage(params, BroadcastConstants.BIND_OAUTH.EXCHANGE);

        return true;
    }

    /**
     * 解绑用户认证信息
     * 
     * @param userId
     * @param identityType
     * @return
     */
    @Lock("'lock:bindOauth:'+#userId")
    public Boolean unBindOauth(Integer userId, UserOauthEnum.IdentityType identityType) {
        UserOauth userOauth = baseMapper.selectByUserIdIdentityType(userId, identityType);
        if (userOauth == null) {
            return false;
        }
        baseMapper.deleteById(userOauth.getId());

        // 发布解绑identifier事件
        Map<String, Object> params = Maps.newHashMap();
        params.put("userId", userId);
        params.put("identityType", identityType);
        params.put("identifier", userOauth.getIdentifier());
        params.put("certificate", userOauth.getCertificate());
        messageSender.sendBroadcastMessage(params, BroadcastConstants.UNBIND_OAUTH.EXCHANGE);

        return true;
    }


    public UserOauth selectByIdentityTypeIdentifier(UserOauthEnum.IdentityType identityType, String identifier) {
        return baseMapper.selectByIdentityTypeIdentifier(identityType, identifier);
    }

    public UserOauth selectByUserIdIdentityType(Integer userId, UserOauthEnum.IdentityType identityType) {
        return baseMapper.selectByUserIdIdentityType(userId, identityType);
    }

    public List<UserOauth> listByUserIds(Collection<Integer> userIds) {
        return baseMapper.listByUserIds(userIds);
    }
}
