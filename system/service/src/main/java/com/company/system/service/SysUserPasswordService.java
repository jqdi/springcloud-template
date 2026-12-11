package com.company.system.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.system.api.request.RemindPasswordExpireReq;
import com.company.system.controller.SysUserPasswordController;
import com.company.system.entity.SysUserPassword;
import com.company.system.feign.client.RetryerFeign;
import com.company.system.mapper.SysUserPasswordMapper;
import com.company.tool.api.request.RetryerInfoReq;

@Service
public class SysUserPasswordService extends ServiceImpl<SysUserPasswordMapper, SysUserPassword>
    implements IService<SysUserPassword> {

    @Autowired
    private RetryerFeign retryerFeign;

    @Value("${sys.password.expire.days:90}")
    private Integer expireDays;

    public SysUserPassword getLastBySysUserId(Integer sysUserId) {
        return baseMapper.selectLastBySysUserId(sysUserId);
    }

    public Integer incrExpireLoginTimes(Integer id) {
        return baseMapper.incrExpireLoginTimesById(id);
    }

    public void saveNewPassword(Integer sysUserId, String password) {
        SysUserPassword sysUserPassword = new SysUserPassword();
        sysUserPassword.setSysUserId(sysUserId);
        sysUserPassword.setPassword(password);
        LocalDateTime expireTime = LocalDateTime.now().plusDays(expireDays);
        sysUserPassword.setExpireTime(expireTime);
        sysUserPassword.setExpireLoginTimes(0);
        baseMapper.insert(sysUserPassword);

        // 埋下提醒任务
        RemindPasswordExpireReq remindPasswordExpireReq = new RemindPasswordExpireReq();
        remindPasswordExpireReq.setSysUserId(sysUserId);
        remindPasswordExpireReq.setSysUserPasswordId(sysUserPassword.getId());

        RetryerInfoReq retryerInfoReq =
            RetryerInfoReq.builder().feignUrl(SysUserPasswordController.NOTIFY_URL_REMINDPASSWORDEXPIRE)
                .jsonParams(remindPasswordExpireReq).nextDisposeTime(expireTime).build();
        retryerFeign.call(retryerInfoReq);
    }
}