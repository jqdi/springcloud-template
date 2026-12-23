package com.company.openapi.util;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import cn.hutool.core.map.MapUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 签名算法：md5（appcode + timestamp + nonce + 业务参数（key字典排序） + appsecret）
 * 
 * @author JQ棣
 *
 */
@Slf4j
public class SignUtil {

	private SignUtil() {
	}

	/**
	 * 生成签名
	 * 
	 * @param appcode
	 *            appcode
	 * @param timestamp
	 *            时间戳（毫秒）
	 * @param nonce
	 *            随机串（建议至少10位）
	 * @param appsecret
	 *            appcode对应的密钥
	 * @return
	 */
	public static String generate(String appcode, long timestamp, String nonce, String appsecret) {
		return generate(appcode, timestamp, nonce, Collections.emptyMap(), "", appsecret);
	}

	/**
	 * 生成签名
	 * 
	 * @param appcode
	 *            appcode
	 * @param timestamp
	 *            时间戳（毫秒）
	 * @param nonce
	 *            随机串（建议至少10位）
	 * @param paramMap
	 *            url参数与form参数
	 * @param appsecret
	 *            appcode对应的密钥
	 * @return
	 */
	public static String generate(String appcode, long timestamp, String nonce, Map<String, Object> paramMap,
			String appsecret) {
		return generate(appcode, timestamp, nonce, paramMap, "", appsecret);
	}

	/**
	 * 生成签名
	 * 
	 * @param appcode
	 *            appcode
	 * @param timestamp
	 *            时间戳（毫秒）
	 * @param nonce
	 *            随机串（建议至少10位）
	 * @param bodyStr
	 *            body参数串
	 * @param appsecret
	 *            appcode对应的密钥
	 * @return
	 */
	public static String generate(String appcode, long timestamp, String nonce, String bodyStr, String appsecret) {
		return generate(appcode, timestamp, nonce, Collections.emptyMap(), bodyStr, appsecret);
	}

	/**
	 * 生成签名
	 * 
	 * @param appcode
	 *            appcode
	 * @param timestamp
	 *            时间戳（毫秒）
	 * @param nonce
	 *            随机串（建议至少10位）
	 * @param paramMap
	 *            url参数与form参数
	 * @param bodyStr
	 *            body参数串
	 * @param appsecret
	 *            appcode对应的密钥
	 * @return
	 */
	public static String generate(String appcode, long timestamp, String nonce, Map<String, Object> paramMap,
			String bodyStr, String appsecret) {
		TreeMap<String, Object> sortParamMap = MapUtil.sort(paramMap);
		String sortSourceStr = sortParamMap.entrySet().stream()
				.filter(v -> StringUtils.isNotBlank(v.getKey()) && v.getValue() != null)
				.map(v -> v.getKey() + "=" + v.getValue()).collect(Collectors.joining("&"));
		String md5SourceStr = appcode + timestamp + nonce + sortSourceStr + bodyStr + appsecret;
		String md5 = SecureUtil.md5(md5SourceStr).toUpperCase();
		log.info("md5SourceStr:{},md5:{}", md5SourceStr, md5);
		return md5;
	}

}