package com.company.adminapi.feign.client;

import com.company.adminapi.feign.FeignConstants;
import com.company.adminapi.feign.fallback.ThrowExceptionFallback;
import com.company.user.api.interfaces.LoginRecordApi;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(value = FeignConstants.USER, path = "/loginRecord", fallbackFactory = ThrowExceptionFallback.class)
public interface LoginRecordFeign extends LoginRecordApi {
}
