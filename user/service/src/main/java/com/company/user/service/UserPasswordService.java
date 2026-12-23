package com.company.user.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.tool.api.request.RetryerInfoReq;
import com.company.user.controller.UserPasswordController;
import com.company.user.entity.UserPassword;
import com.company.user.feign.client.RetryerFeign;
import com.company.user.mapper.user.UserPasswordMapper;
import com.company.user.request.RemindPasswordExpireReq;

@Service
public class UserPasswordService extends ServiceImpl<UserPasswordMapper, UserPassword> implements IService<UserPassword> {

    @Autowired
    private RetryerFeign retryerFeign;

    @Value("${user.password.expire.days:90}")
    private Integer expireDays;

    public UserPassword getLastByUserId(Integer userId) {
        return baseMapper.selectLastByUserId(userId);
    }

    public Integer incrExpireLoginTimes(Integer id) {
        return baseMapper.incrExpireLoginTimesById(id);
    }

    public void saveNewPassword(Integer userId, String password) {
        UserPassword userPassword = new UserPassword();
        userPassword.setUserId(userId);
        userPassword.setPassword(password);
        LocalDateTime expireTime = LocalDateTime.now().plusDays(expireDays);
        userPassword.setExpireTime(expireTime);
        userPassword.setExpireLoginTimes(0);
        baseMapper.insert(userPassword);

        // 埋下提醒任务
        RemindPasswordExpireReq remindPasswordExpireReq = new RemindPasswordExpireReq();
        remindPasswordExpireReq.setUserId(userId);
        remindPasswordExpireReq.setUserPasswordId(userPassword.getId());

        RetryerInfoReq retryerInfoReq = RetryerInfoReq.builder().feignUrl(UserPasswordController.NOTIFY_URL_REMINDPASSWORDEXPIRE)
            .jsonParams(remindPasswordExpireReq).nextDisposeTime(expireTime).build();
        retryerFeign.call(retryerInfoReq);
    }
}