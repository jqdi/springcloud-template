package com.company.user.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

import com.company.user.feign.FeignConstants;
import com.company.user.feign.fallback.ThrowExceptionFallback;
import com.company.tool.api.interfaces.SmsApi;

@FeignClient(value = FeignConstants.TOOL, path = "/sms", fallbackFactory = ThrowExceptionFallback.class)
public interface SmsFeign extends SmsApi {
}
