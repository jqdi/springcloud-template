package com.company.adminapi.controller.converter;


import com.company.adminapi.converter.ds.ConverterDataSource;
import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.adminapi.util.AuditUserUtil;
import com.company.framework.context.SpringContextUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 系统用户（id转nickname），兼容审计字段的 device:userId 格式
 */
public class UserIdNicknameConverter implements ConverterDataSource {

	@Override
	public Map<Object, String> getFieldConverterValue(Set<Object> fieldValueSet) {
		Map<Object, Integer> fieldValueIdMap = new HashMap<>();
		Set<Integer> userIdSet = new HashSet<>();
		for (Object fieldValue : fieldValueSet) {
			Integer userId = AuditUserUtil.parseUserId(fieldValue);
			if (userId == null) {
				continue;
			}
			fieldValueIdMap.put(fieldValue, userId);
			userIdSet.add(userId);
		}
		if (userIdSet.isEmpty()) {
			return Collections.emptyMap();
		}

        UserInfoFeign userInfoFeign = SpringContextUtil.getBean(UserInfoFeign.class);
		Map<Integer, String> idNicknameMap = userInfoFeign.mapNicknameById(userIdSet);
		if (idNicknameMap == null) {
			return Collections.emptyMap();
		}

		Map<Object, String> fieldConverterMap = new HashMap<>();
		for (Map.Entry<Object, Integer> entry : fieldValueIdMap.entrySet()) {
			String nickname = idNicknameMap.get(entry.getValue());
			if (nickname == null) {
				continue;
			}
			fieldConverterMap.put(entry.getKey(), nickname);
		}
		return fieldConverterMap;
	}

}
