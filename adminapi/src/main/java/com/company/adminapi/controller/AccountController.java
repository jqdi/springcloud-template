package com.company.adminapi.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.company.adminapi.constants.Constants;
import com.company.adminapi.feign.client.UserInfoFeign;
import com.company.adminapi.feign.client.UserPasswordFeign;
import com.company.adminapi.feign.client.VerifyCodeFeign;
import com.company.adminapi.req.LoginReq;
import com.company.adminapi.resp.LoginResp;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.globalresponse.ExceptionUtil;
import com.company.framework.messagedriven.MessageSender;
import com.company.framework.messagedriven.constants.BroadcastConstants;
import com.company.token.TokenParams;
import com.company.token.TokenService;
import com.company.token.accesscontrol.annotation.RequireLogin;
import com.company.tool.api.response.CaptchaResp;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.response.UserPasswordTipsResp;
import com.google.common.collect.Maps;

import io.github.jqdi.easylogin.core.LoginClient;
import io.github.jqdi.easylogin.core.LoginParams;
import io.github.jqdi.easylogin.core.exception.LoginException;
import io.github.jqdi.easylogin.spring.boot.starter.LoginType;

/**
 * 账户（验证码、登录、登出）
 */
@RestController
@RequestMapping("/account")
public class AccountController {

	@Autowired
	private UserInfoFeign userInfoFeign;
	@Autowired
	private UserPasswordFeign userPasswordFeign;
	@Autowired
	private TokenService tokenService;
	@Autowired
	private VerifyCodeFeign verifyCodeFeign;
	@Autowired
	private MessageSender messageSender;

	@Autowired
	@Qualifier(LoginType.USERNAME_PASSWORD_CODE)
	private LoginClient loginClient;

	@Value("${token.name}")
	private String headerToken;

	@Value("${token.prefix:}")
	private String tokenPrefix;

	@GetMapping(value = "/captcha")
	public CaptchaResp captcha() {
		return verifyCodeFeign.captcha(Constants.VerifyCodeType.ADMIN_LOGIN);
	}

	@PostMapping(value = "/login")
    public LoginResp login(@Valid @RequestBody LoginReq loginReq) {
        String username = loginReq.getUsername();
        String userIdStr = null;
        try {
            userIdStr = loginClient.login(LoginParams.builder()
                .usernamePasswordCode(username, loginReq.getPassword(), loginReq.getUuid() + ":" + loginReq.getCode()).build());
        } catch (LoginException e) {
            ExceptionUtil.throwException(e.getMessage());
        }
        Integer userId = Integer.valueOf(userIdStr);

        Boolean exists = userInfoFeign.clientTypeExistByUser(userId, UserClientEnum.ClientType.MANAGE);
        if (!exists) {
            ExceptionUtil.throwException("账号不存在");
        }

        UserPasswordTipsResp userPasswordTipsResp = userPasswordFeign.getPasswordTipsByUserId(userId);
        if (!userPasswordTipsResp.getCanUse()) {
            ExceptionUtil.throwException(userPasswordTipsResp.getPasswordTips());
        }

		String device = "ADMIN"; // 此次登录的客户端设备类型, 用于[同端互斥登录]时指定此次登录的设备类型
		TokenParams tokenParams = new TokenParams(userIdStr, device);
		String tokenValue = tokenService.generate(tokenParams);
		if (StringUtils.isNoneBlank(tokenPrefix)) {
			tokenValue = tokenPrefix + " " + tokenValue;
		}

		publishLoginEvent(userId, device);

        LoginResp resp = new LoginResp();
        resp.setToken(tokenValue);
		resp.setTips(userPasswordTipsResp.getPasswordTips());
        return resp;
	}

	// 发布登录事件
	private void publishLoginEvent(Integer userId, String device) {
		Map<String, Object> params = Maps.newHashMap();
        params.put("clientType", UserClientEnum.ClientType.MANAGE.getCode());
        params.put("device", device);
        params.put("userId", userId);
        params.put("httpContextHeader", HeaderContextUtil.httpContextHeader());
        params.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		messageSender.sendBroadcastMessage(params, BroadcastConstants.USER_LOGIN.EXCHANGE);
	}

	@RequireLogin
	@PostMapping(value = "/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        String token = request.getHeader(headerToken);
        if (StringUtils.isBlank(token)) {
            return Collections.singletonMap("value", "登出成功");
        }

        TokenParams tokenParams = tokenService.invalid(token);
        if (tokenParams == null) {
            return Collections.singletonMap("value", "登出成功");
        }
        String userId = tokenParams.getUserId();
        String device = tokenParams.getDevice();

        // 发布登出事件
        Map<String, Object> params = Maps.newHashMap();
        params.put("device", device);
        params.put("userId", userId);
        params.put("httpContextHeader", HeaderContextUtil.httpContextHeader());
        params.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        messageSender.sendBroadcastMessage(params, BroadcastConstants.USER_LOGOUT.EXCHANGE);

        return Collections.singletonMap("value", "登出成功");
	}
}
