package com.company.user.api.interfaces;

import java.util.Collection;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.request.AssignUserReq;
import com.company.user.api.request.RegisterUserReq;
import com.company.user.api.response.UserInfoResp;

public interface UserInfoApi {

    @RequestMapping("/registerUser")
    UserInfoResp registerUser(@RequestBody RegisterUserReq registerUserReq);

    @RequestMapping("/assignUser")
    Integer assignUser(@RequestBody AssignUserReq assignUserReq);

    @RequestMapping("/clientTypeExistByUser")
    Boolean clientTypeExistByUser(@RequestParam("userId") Integer userId,
        @RequestParam("clientType") UserClientEnum.ClientType clientType);

    @RequestMapping("/getById")
    UserInfoResp getById(@RequestParam("id") Integer id);

    @RequestMapping("/mapNicknameById")
    Map<Integer, String> mapNicknameById(@RequestBody Collection<Integer> idList);
}