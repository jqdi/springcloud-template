package com.company.user.api.interfaces;


import java.util.Map;

import com.company.user.api.request.SaveNewPasswordReq;
import com.company.user.api.response.UserPasswordTipsResp;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface UserPasswordApi {

	@GetMapping("/getPasswordByUserId")
    Map<String, String> getPasswordByUserId(@RequestParam("userId") Integer userId);

	@GetMapping("/getPasswordTipsByUserId")
    UserPasswordTipsResp getPasswordTipsByUserId(@RequestParam("userId") Integer userId);

	@PostMapping("/saveNewPassword")
	Void saveNewPassword(@RequestBody SaveNewPasswordReq saveNewPasswordReq);
}