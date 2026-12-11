package com.company.user.request;

import lombok.Data;

@Data
public class RemindPasswordExpireReq {
	private Integer userId;
	private Integer userPasswordId;
}