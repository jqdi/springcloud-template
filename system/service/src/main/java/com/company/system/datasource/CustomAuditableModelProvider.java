package com.company.system.datasource;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.company.datasource.AuditableModelProvider;
import com.company.datasource.mybatisplus.activerecord.AuditableModel;
import com.company.framework.context.HeaderContextUtil;

@Component
public class CustomAuditableModelProvider implements AuditableModelProvider {

    @Override
    public AuditableModel<?> getAuditableModel() {
        String userId = HeaderContextUtil.currentUserId();
        LocalDateTime now = LocalDateTime.now();

        AuditableModel<?> auditableModel = new AuditableModel<>();
        auditableModel.setCreateTime(now);
        auditableModel.setCreateBy(userId);
        auditableModel.setUpdateTime(now);
        auditableModel.setUpdateBy(userId);
        return auditableModel;
    }
}
