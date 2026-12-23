package com.company.openapi.constant;

import com.company.framework.constant.HeaderConstants;

public interface OpenapiConstants {
    String HEADER_APPCODE = HeaderConstants.HEADER_APPCODE;// 应用编码，写死到前端
    String HEADER_TIMESTAMP = "x-timestamp";// 时间戳
    String HEADER_NONCESTR = "x-noncestr";// 随机值
    String HEADER_SIGN = "x-sign";// 签名
}
