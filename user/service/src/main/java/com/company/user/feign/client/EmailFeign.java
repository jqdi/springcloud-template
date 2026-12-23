package com.company.user.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

import com.company.tool.api.interfaces.EmailApi;
import com.company.user.feign.FeignConstants;
import com.company.user.feign.fallback.ThrowExceptionFallback;

@FeignClient(value = FeignConstants.TOOL, path = "/email", fallbackFactory = ThrowExceptionFallback.class)
public interface EmailFeign extends EmailApi {
}
