package com.company.user.api.interfaces;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.company.common.response.PageResp;
import com.company.user.api.request.UpdateNicknameAvatarReq;
import org.springframework.web.bind.annotation.*;

import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.request.AssignUserReq;
import com.company.user.api.request.RegisterUserReq;
import com.company.user.api.response.UserInfoResp;

public interface UserInfoApi {

    @GetMapping("/page")
    PageResp<UserInfoResp> page(@RequestParam(value = "current") Long current, @RequestParam(value = "size") Long size,
        @RequestParam(value = "userIds", required = false) Collection<Integer> userIds,
        @RequestParam(value = "nickname", required = false) String nickname,
        @RequestParam(value = "createTimeStart", required = false) String createTimeStart,
        @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd,
        @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart,
        @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

    @GetMapping("/list")
    List<UserInfoResp> list(@RequestParam(value = "userIds", required = false) Collection<Integer> userIds,
        @RequestParam(value = "nickname", required = false) String nickname,
        @RequestParam(value = "createTimeStart", required = false) String createTimeStart,
        @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd,
        @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart,
        @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

    @GetMapping("/query")
    UserInfoResp query(@RequestParam("id") Integer id);

    @RequestMapping("/registerUser")
    UserInfoResp registerUser(@RequestBody RegisterUserReq registerUserReq);

    @RequestMapping("/assignUser")
    Integer assignUser(@RequestBody AssignUserReq assignUserReq);

    @RequestMapping("/updateNicknameAvatar")
    Boolean updateNicknameAvatar(@RequestBody UpdateNicknameAvatarReq updateNicknameAvatarReq);

    @RequestMapping("/clientTypeExistByUser")
    Boolean clientTypeExistByUser(@RequestParam("userId") Integer userId,
        @RequestParam("clientType") UserClientEnum.ClientType clientType);

    @RequestMapping("/getById")
    UserInfoResp getById(@RequestParam("id") Integer id);

    @RequestMapping("/mapNicknameById")
    Map<Integer, String> mapNicknameById(@RequestBody Collection<Integer> idList);
}