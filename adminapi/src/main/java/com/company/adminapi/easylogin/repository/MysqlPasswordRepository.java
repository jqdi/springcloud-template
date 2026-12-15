package com.company.adminapi.easylogin.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.company.adminapi.feign.client.UserOauthFeign;
import com.company.adminapi.feign.client.UserPasswordFeign;
import com.company.adminapi.util.PassWordUtil;

import io.github.jqdi.easylogin.core.repository.PasswordRepository;

@Component
public class MysqlPasswordRepository implements PasswordRepository {
    @Autowired
    private UserOauthFeign userOauthFeign;
    @Autowired
    private UserPasswordFeign userPasswordFeign;

    @Override
    public boolean checkPassword(String userId, String password) {
        // 密码只有1个，可以记录到userOauth（二选一）
        /*
        String passwordDB = userOauthFeign.selectCertificate(Integer.valueOf(userId), UserOauthEnum.IdentityType.PASSWORD).values()
                .iterator().next();
        */

        // 密码会过期，单独设计表存储（二选一）
        String passwordDB = userPasswordFeign.getPasswordByUserId(Integer.valueOf(userId)).values().iterator().next();

        String md5Password = PassWordUtil.md5(password);
        return md5Password.equals(passwordDB);
    }
}