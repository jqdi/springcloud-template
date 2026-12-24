package com.company.user.api.request;

import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UpdateNicknameAvatarReq {
    @NotNull(message = "用户ID不能为空")
    private Integer userId;

    private String nickname;

    private String avatar;
}
