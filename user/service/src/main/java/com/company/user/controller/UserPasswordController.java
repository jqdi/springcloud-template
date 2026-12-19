package com.company.user.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.framework.globalresponse.ExceptionUtil;
import com.company.tool.api.enums.EmailEnum;
import com.company.tool.api.enums.SmsEnum;
import com.company.tool.api.request.RetryerInfoReq;
import com.company.tool.api.request.SendEmailReq;
import com.company.tool.api.request.SendSmsReq;
import com.company.tool.api.response.RetryerResp;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.interfaces.UserPasswordApi;
import com.company.user.api.request.SaveNewPasswordReq;
import com.company.user.api.response.UserPasswordTipsResp;
import com.company.user.entity.UserOauth;
import com.company.user.entity.UserPassword;
import com.company.user.feign.FeignConstants;
import com.company.user.feign.client.EmailFeign;
import com.company.user.feign.client.RetryerFeign;
import com.company.user.feign.client.SmsFeign;
import com.company.user.request.RemindPasswordExpireReq;
import com.company.user.service.UserInfoService;
import com.company.user.service.UserOauthService;
import com.company.user.service.UserPasswordService;
import com.google.common.collect.Maps;

import cn.hutool.core.date.LocalDateTimeUtil;

@RestController
@RequestMapping("/userPassword")
public class UserPasswordController implements UserPasswordApi {
    public static final String NOTIFY_URL_REMINDPASSWORDEXPIRE = FeignConstants
			.feignUrl("/userPassword/remindPasswordExpire");

	@Autowired
	private UserPasswordService userPasswordService;
	@Autowired
	private UserOauthService userOauthService;
	@Autowired
	private RetryerFeign retryerFeign;
	@Autowired
	private EmailFeign emailFeign;
	@Autowired
	private SmsFeign smsFeign;

	@Value("${sys.password.maxExpireLoginTimes:3}")
	private Integer maxExpireLoginTimes;

	@Value("${sys.password.remind.days:7}")
	private Integer remindDays;

	@Value("${sys.password.expire.days:90}")
	private Integer expireDays;

	@Override
	public Map<String, String> getPasswordByUserId(Integer userId) {
        UserPassword userPassword = userPasswordService.getLastByUserId(userId);
        if (userPassword == null) {
            ExceptionUtil.throwException("密码未配置");
        }
        return Collections.singletonMap("value", userPassword.getPassword());
	}

    @Override
    public UserPasswordTipsResp getPasswordTipsByUserId(Integer userId) {
        UserPassword userPassword = userPasswordService.getLastByUserId(userId);
        if (userPassword == null) {
            ExceptionUtil.throwException("密码未配置");
        }

		UserPasswordTipsResp resp = new UserPasswordTipsResp();
		LocalDateTime now = LocalDateTime.now();
		if (userPassword.getExpireTime().compareTo(now) > 0) {// 未过期
			resp.setCanUse(true);
			long days = LocalDateTimeUtil.between(now, userPassword.getExpireTime(), ChronoUnit.DAYS);
			if (days < remindDays) {// 7天内过期
				resp.setPasswordTips("您的密码还有" + (days + 1) + "天过期，请及时更改密码");
			}
			return resp;
		}

		// 密码过期后，再给3次登录机会，登录后修改密码
		if (userPassword.getExpireLoginTimes() < maxExpireLoginTimes) {
			resp.setCanUse(true);
			resp.setPasswordTips("您的密码已过期，未修改密码之前，您还能登录系统"
					+ (maxExpireLoginTimes - userPassword.getExpireLoginTimes() - 1) + "次，请及时更改密码");
			return resp;
		}

		resp.setCanUse(false);
		resp.setPasswordTips("密码已过期，请联系管理员重置");
		return resp;
    }

	@Override
    public Void saveNewPassword(SaveNewPasswordReq saveNewPasswordReq) {
        UserPassword lastUserPassword = userPasswordService.getLastByUserId(saveNewPasswordReq.getUserId());
        if (lastUserPassword != null && StringUtils.equals(saveNewPasswordReq.getPassword(), lastUserPassword.getPassword())) {
            return null;
        }

		UserPassword userPassword = new UserPassword();
		userPassword.setUserId(saveNewPasswordReq.getUserId());
		userPassword.setPassword(saveNewPasswordReq.getPassword());
		LocalDateTime expireTime = LocalDateTime.now().plusDays(expireDays);
		userPassword.setExpireTime(expireTime);
		userPassword.setExpireLoginTimes(0);
		userPasswordService.save(userPassword);

		// 埋下提醒任务
		RemindPasswordExpireReq remindPasswordExpireReq = new RemindPasswordExpireReq();
		remindPasswordExpireReq.setUserId(saveNewPasswordReq.getUserId());
		remindPasswordExpireReq.setUserPasswordId(userPassword.getId());

		RetryerInfoReq retryerInfoReq = RetryerInfoReq.builder()
				.feignUrl(NOTIFY_URL_REMINDPASSWORDEXPIRE)
				.jsonParams(remindPasswordExpireReq)
				.nextDisposeTime(expireTime)
				.build();
		retryerFeign.call(retryerInfoReq);

		return null;
	}

	/**
	 * 提醒密码过期(使用restTemplate的方式调用)
	 */
	@PostMapping("/remindPasswordExpire")
	public RetryerResp remindPasswordExpire(@RequestBody RemindPasswordExpireReq remindPasswordExpireReq) {
		Integer userId = remindPasswordExpireReq.getUserId();
		Integer userPasswordId = remindPasswordExpireReq.getUserPasswordId();
		UserPassword userPassword = userPasswordService.getLastByUserId(userId);
		if (!userPasswordId.equals(userPassword.getId())) {
			// 最新密码已经不是该密码了
            return RetryerResp.end();
		}

		// 发送时间调到（09:00~18:30）工作时间内
		LocalDateTime now = LocalDateTime.now();
		LocalTime nowtime = LocalTime.now();

		LocalTime start = LocalTime.of(9, 0);
		LocalTime end = LocalTime.of(18, 30);

		LocalDateTime planSendTime = now;
		if (nowtime.isBefore(start)) {
			planSendTime = LocalDateTime.of(now.toLocalDate(), start);
		} else if (nowtime.isAfter(end)) {
			planSendTime = LocalDateTime.of(now.toLocalDate(), start).plusDays(1);// 第二天再发
		}
		LocalDateTime overTime = planSendTime.plusDays(remindDays);

		// 通知用户密码即将过期
		long days = LocalDateTimeUtil.between(now, userPassword.getExpireTime(), ChronoUnit.DAYS);
		String daysStr = String.valueOf(days + 1);

        UserOauth userOauthEmail = userOauthService.selectByUserIdIdentityType(userId, UserOauthEnum.IdentityType.EMAIL);
		if (userOauthEmail != null) {// 发邮件
			SendEmailReq sendEmailReq = new SendEmailReq();
            String email = userOauthEmail.getIdentifier();
            sendEmailReq.setEmail(email);
			Map<String, String> templateParamMap = Maps.newHashMap();
			templateParamMap.put("days", daysStr);
			sendEmailReq.setTemplateParamMap(templateParamMap);
			sendEmailReq.setType(EmailEnum.Type.REMIND_PASSWORD_EXPIRE);
			sendEmailReq.setPlanSendTime(planSendTime);
			sendEmailReq.setOverTime(overTime);
			emailFeign.send(sendEmailReq);
		}

        UserOauth userOauthMobile = userOauthService.selectByUserIdIdentityType(userId, UserOauthEnum.IdentityType.MOBILE);
		if (userOauthMobile != null) {// 发短信
			SendSmsReq sendEmailReq = new SendSmsReq();
            String mobile = userOauthMobile.getIdentifier();
			sendEmailReq.setMobile(mobile);
			Map<String, String> templateParamMap = Maps.newHashMap();
			templateParamMap.put("days", daysStr);
			sendEmailReq.setTemplateParamMap(templateParamMap);
			sendEmailReq.setType(SmsEnum.Type.REMIND_PASSWORD_EXPIRE);
			sendEmailReq.setPlanSendTime(planSendTime);
			sendEmailReq.setOverTime(overTime);
			smsFeign.send(sendEmailReq);
		}
        return RetryerResp.end();
	}
}
