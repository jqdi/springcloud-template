package com.company.adminapi.controller.converter;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.company.adminapi.converter.ds.ConverterDataSource;
import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.framework.context.SpringContextUtil;

public class UserIdNicknameConverter implements ConverterDataSource {

    @Override
    public Map<Object, String> getFieldConverterValue(Set<Object> fieldValueSet) {
        UserInfoFeign userInfoFeign = SpringContextUtil.getBean(UserInfoFeign.class);

        Set<Integer> userIdSet = fieldValueSet.stream().map(v -> (Integer)v).collect(Collectors.toSet());
        Map<Integer, String> idNicknameMap = userInfoFeign.mapNicknameById(userIdSet);

        return idNicknameMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

}
