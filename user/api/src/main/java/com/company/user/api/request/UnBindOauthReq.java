package com.company.user.api.request;

import javax.validation.constraints.NotNull;

import com.company.user.api.enums.UserOauthEnum;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UnBindOauthReq {
	
	@NotNull(message = "用户ID不能为空")
	private Integer userId;
	
	@NotNull(message = "账号类型不能为空")
	private UserOauthEnum.IdentityType identityType;
}
