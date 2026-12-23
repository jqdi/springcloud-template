package com.company.adminapi.feign.client;

import com.company.user.api.interfaces.UserPasswordApi;
import org.springframework.cloud.openfeign.FeignClient;

import com.company.adminapi.feign.FeignConstants;
import com.company.adminapi.feign.fallback.ThrowExceptionFallback;
import com.company.user.api.interfaces.UserInfoApi;

@FeignClient(value = FeignConstants.USER, path = "/userPassword", fallbackFactory = ThrowExceptionFallback.class)
public interface UserPasswordFeign extends UserPasswordApi {
}
