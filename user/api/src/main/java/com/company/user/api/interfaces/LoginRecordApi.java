package com.company.user.api.interfaces;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.company.common.response.PageResp;
import com.company.user.api.request.LoginRecordReq;
import com.company.user.api.response.LoginRecordResp;

public interface LoginRecordApi {

	@GetMapping("/page")
	PageResp<LoginRecordResp> page(@RequestParam(value = "current") Long current, @RequestParam(value = "size") Long size, @RequestParam(value = "userId", required = false) Integer userId, @RequestParam(value = "loginTimeStart", required = false) String loginTimeStart, @RequestParam(value = "loginTimeEnd", required = false) String loginTimeEnd, @RequestParam(value = "account", required = false) String account, @RequestParam(value = "device", required = false) String device, @RequestParam(value = "platform", required = false) String platform, @RequestParam(value = "operator", required = false) String operator, @RequestParam(value = "version", required = false) String version, @RequestParam(value = "deviceid", required = false) String deviceid, @RequestParam(value = "channel", required = false) String channel, @RequestParam(value = "ip", required = false) String ip, @RequestParam(value = "address", required = false) String address, @RequestParam(value = "source", required = false) String source, @RequestParam(value = "lang", required = false) String lang, @RequestParam(value = "createTimeStart", required = false) String createTimeStart, @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd, @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart, @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

	@GetMapping("/list")
	List<LoginRecordResp> list(@RequestParam(value = "userId", required = false) Integer userId, @RequestParam(value = "loginTimeStart", required = false) String loginTimeStart, @RequestParam(value = "loginTimeEnd", required = false) String loginTimeEnd, @RequestParam(value = "account", required = false) String account, @RequestParam(value = "device", required = false) String device, @RequestParam(value = "platform", required = false) String platform, @RequestParam(value = "operator", required = false) String operator, @RequestParam(value = "version", required = false) String version, @RequestParam(value = "deviceid", required = false) String deviceid, @RequestParam(value = "channel", required = false) String channel, @RequestParam(value = "ip", required = false) String ip, @RequestParam(value = "address", required = false) String address, @RequestParam(value = "source", required = false) String source, @RequestParam(value = "lang", required = false) String lang, @RequestParam(value = "createTimeStart", required = false) String createTimeStart, @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd, @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart, @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

	@GetMapping("/query")
	LoginRecordResp query(@RequestParam("id") Integer id);

}
