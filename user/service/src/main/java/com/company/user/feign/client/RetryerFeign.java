package com.company.user.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

import com.company.tool.api.interfaces.RetryerApi;
import com.company.user.feign.FeignConstants;
import com.company.user.feign.fallback.ThrowExceptionFallback;

@FeignClient(value = FeignConstants.TOOL, path = "/retryer", fallbackFactory = ThrowExceptionFallback.class)
public interface RetryerFeign extends RetryerApi {
}
