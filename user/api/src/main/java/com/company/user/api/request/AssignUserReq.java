package com.company.user.api.request;

import javax.validation.constraints.NotNull;

import com.company.user.api.enums.UserClientEnum;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AssignUserReq {
    @NotNull(message = "客户端类型不能为空")
    private UserClientEnum.ClientType clientType;

    private String mobile;

    private String email;

    private String username;
}
