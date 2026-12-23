package com.company.user.api.response;

import lombok.Data;

@Data
public class UserPasswordTipsResp {
	/**
	 * 密码是否可用?
	 */
	private Boolean canUse;

	/**
	 * 密码提醒
	 */
	private String passwordTips;
}
