package com.company.adminapi.controller.converter;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.company.adminapi.converter.ds.ConverterDataSource;
import com.company.adminapi.feign.client.SysDeptFeign;
import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.framework.context.SpringContextUtil;

public class DeptIdNameConverter implements ConverterDataSource {

    @Override
    public Map<Object, String> getFieldConverterValue(Set<Object> fieldValueSet) {
        SysDeptFeign sysDeptFeign = SpringContextUtil.getBean(SysDeptFeign.class);

        Set<Integer> deptIdSet = fieldValueSet.stream().map(v -> (Integer)v).collect(Collectors.toSet());
        Map<Integer, String> idNameMap = sysDeptFeign.mapNameById(deptIdSet);

        return idNameMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

}
