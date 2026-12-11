package com.company.user.api.request;

import lombok.Data;

@Data
public class SaveNewPasswordReq {
	private Integer userId;
	private String password;
}