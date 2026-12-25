package com.company.adminapi.controller;

import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.company.system.api.response.SysRoleResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import com.company.adminapi.annotation.OperationLog;
import com.company.adminapi.annotation.RequirePermissions;
import com.company.adminapi.controller.converter.DeptIdNameConverter;
import com.company.adminapi.controller.converter.UserIdNicknameConverter;
import com.company.adminapi.converter.annotation.RespConverter;
import com.company.adminapi.easyexcel.ExcelUtil;
import com.company.adminapi.enums.OperationLogEnum.BusinessType;
import com.company.adminapi.excel.SysUserExcel;
import com.company.adminapi.feign.client.*;
import com.company.adminapi.req.AssignUserReq;
import com.company.adminapi.req.UserUpdateReq;
import com.company.adminapi.resp.SysUserResp;
import com.company.adminapi.util.PassWordUtil;
import com.company.common.response.PageResp;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.globalresponse.ExceptionUtil;
import com.company.system.api.request.SysUserAssignDeptReq;
import com.company.system.api.request.SysUserAssignRoleReq;
import com.company.system.api.response.SysUserInfoResp;
import com.company.token.accesscontrol.annotation.RequireLogin;
import com.company.user.api.enums.UserClientEnum;
import com.company.user.api.enums.UserOauthEnum;
import com.company.user.api.request.SaveNewPasswordReq;
import com.company.user.api.request.UnBindOauthReq;
import com.company.user.api.request.UpdateNicknameAvatarReq;
import com.company.user.api.request.UserOauthReq;
import com.company.user.api.response.UserInfoResp;
import com.company.user.api.response.UserOauthResp;

import cn.hutool.core.util.StrUtil;

@RequireLogin
@RestController
@RequestMapping("/sysUser")
public class SysUserController {

    @Autowired
    private UserInfoFeign userInfoFeign;
    @Autowired
    private UserOauthFeign userOauthFeign;
    @Autowired
    private UserPasswordFeign userPasswordFeign;
    @Autowired
    private SysRoleFeign sysRoleFeign;
    @Autowired
    private SysDeptFeign sysDeptFeign;

    @RespConverter(field = "createBy", newField = "createByNickname", dataSource = UserIdNicknameConverter.class)
    @RequirePermissions("system:sysUser:query")
    @GetMapping("/page")
    public PageResp<SysUserResp> page(@NotNull @Min(value = 1) Long current, @NotNull Long size, String username, String nickname,
        String email, String mobile, String sex, String status, Integer deptId, String createTimeStart, String createTimeEnd,
        String updateTimeStart, String updateTimeEnd) {
        // 账号、手机号、邮箱精确匹配 -> 用户ID
        Integer userId = null;
        if (StrUtil.isNotBlank(username)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.USERNAME, username);
            if (userOauthResp == null) {
                return PageResp.empty();
            }
            userId = userOauthResp.getUserId();
        }
        if (StrUtil.isNotBlank(mobile)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.MOBILE, mobile);
            if (userOauthResp == null) {
                return PageResp.empty();
            }
            if (userId != null && !userOauthResp.getUserId().equals(userId)) {
                return PageResp.empty();
            }
            userId = userOauthResp.getUserId();
        }
        if (StrUtil.isNotBlank(email)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.EMAIL, email);
            if (userOauthResp == null) {
                return PageResp.empty();
            }
            if (userId != null && !userOauthResp.getUserId().equals(userId)) {
                return PageResp.empty();
            }
            userId = userOauthResp.getUserId();
        }

        // 按部门筛选用户（sys_user_dept）
        Set<Integer> userIdSet = null;
        if (userId != null) {
            userIdSet = new HashSet<>();
            userIdSet.add(userId);
        }
        if (deptId != null) {
            Set<Integer> deptUserIdSet = sysDeptFeign.listUserIdByDeptId(deptId);
            if (CollectionUtils.isEmpty(deptUserIdSet)) {
                return PageResp.empty();
            }
            if (userIdSet == null) {
                userIdSet = deptUserIdSet;
            } else {
                userIdSet.retainAll(deptUserIdSet);
            }
        }
        if (userIdSet != null && userIdSet.isEmpty()) {
            return PageResp.empty();
        }

        PageResp<UserInfoResp> pageResp = userInfoFeign.page(current, size, userIdSet, nickname, createTimeStart, createTimeEnd,
            updateTimeStart, updateTimeEnd);
        List<UserInfoResp> list = pageResp.getList();
        if (CollectionUtils.isEmpty(list)) {
            return PageResp.of(pageResp.getTotal(), Collections.emptyList());
        }

        List<Integer> userIds = list.stream().map(UserInfoResp::getId).collect(Collectors.toList());
        List<UserOauthResp> userOauthRespList = userOauthFeign.listByUserIds(userIds);
        Map<String, String> userIdIdentityTypeIdentifierMap = userOauthRespList.stream().collect(Collectors
            .toMap(v -> v.getUserId() + "_" + UserOauthEnum.IdentityType.of(v.getIdentityType()), UserOauthResp::getIdentifier));

        Map<Integer, Set<Integer>> userDeptMap = sysDeptFeign.mapDeptIdsByUserIds(userIds);

        List<SysUserResp> sysUserList = list.stream().map(v -> {
            SysUserResp sysUserResp = new SysUserResp();
            sysUserResp.setId(v.getId());
            sysUserResp.setUsername(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.USERNAME));
            sysUserResp.setNickname(v.getNickname());
            sysUserResp.setEmail(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.EMAIL));
            sysUserResp.setMobile(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.MOBILE));
            sysUserResp.setAvatar(v.getAvatar());

            Set<Integer> deptIds = userDeptMap.getOrDefault(sysUserResp.getId(), Collections.emptySet());
            sysUserResp.setDeptId(deptIds.isEmpty() ? null : deptIds.iterator().next());
            sysUserResp.setCreateTime(v.getCreateTime());
            sysUserResp.setCreateBy(v.getCreateBy());
            return sysUserResp;
        }).collect(Collectors.toList());

        return PageResp.of(pageResp.getTotal(), sysUserList);
    }

    @RespConverter(field = "createBy", newField = "createByNickname", dataSource = UserIdNicknameConverter.class)
    @RespConverter(field = "deptId", newField = "deptName", dataSource = DeptIdNameConverter.class)
    @RequirePermissions("system:sysUser:query")
    @GetMapping("/query")
    public SysUserResp query(@NotNull Integer id) {
        UserInfoResp userInfoResp = userInfoFeign.getById(id);
        if (userInfoResp == null) {
            ExceptionUtil.throwException("用户不存在");
            return null;
        }

        List<Integer> userIds = Collections.singletonList(userInfoResp.getId());
        List<UserOauthResp> userOauthRespList = userOauthFeign.listByUserIds(userIds);
        Map<UserOauthEnum.IdentityType, String> identityTypeIdentifierMap = userOauthRespList.stream()
            .collect(Collectors.toMap(v -> UserOauthEnum.IdentityType.of(v.getIdentityType()), UserOauthResp::getIdentifier));

        SysUserResp resp = new SysUserResp();
        resp.setId(userInfoResp.getId());
        resp.setUsername(identityTypeIdentifierMap.get(UserOauthEnum.IdentityType.USERNAME));
        resp.setNickname(userInfoResp.getNickname());
        resp.setEmail(identityTypeIdentifierMap.get(UserOauthEnum.IdentityType.EMAIL));
        resp.setMobile(identityTypeIdentifierMap.get(UserOauthEnum.IdentityType.MOBILE));
        resp.setAvatar(userInfoResp.getAvatar());

        Set<Integer> deptIds = sysDeptFeign.listDeptIdByUserId(id);
        if (deptIds == null) {
            deptIds = Collections.emptySet();
        }
        resp.setDeptId(deptIds.isEmpty() ? null : deptIds.iterator().next());
        resp.setCreateTime(userInfoResp.getCreateTime());
        resp.setCreateBy(userInfoResp.getCreateBy());
        return resp;
    }

    @OperationLog(title = "用户信息保存", businessType = BusinessType.INSERT)
    @RequirePermissions("system:sysUser:save")
    @PostMapping("/save")
    public Boolean save(@RequestBody @Valid AssignUserReq assignUserReq) {
        // 按需校验参数
        com.company.user.api.request.AssignUserReq assignUser = new com.company.user.api.request.AssignUserReq();
        assignUser.setClientType(UserClientEnum.ClientType.MANAGE);
        assignUser.setMobile(assignUserReq.getMobile());
        assignUser.setEmail(assignUserReq.getEmail());
        assignUser.setUsername(assignUserReq.getUsername());
        Integer userId = userInfoFeign.assignUser(assignUser);

        // 账号与密码解耦，单独处理
        // tips: 防密码泄漏，可以随机生成一个高复杂度的密码，通过短信、邮件方式触达用户

        /*
        // 密码永久的，可以记录到userOauth（二选一）
        UserOauthReq userOauthReq = new UserOauthReq();
        userOauthReq.setUserId(userId);
        userOauthReq.setIdentityType(UserOauthEnum.IdentityType.PASSWORD);
        userOauthReq.setIdentifier(String.valueOf(userId));
        userOauthReq.setCertificate(PassWordUtil.md5(assignUserReq.getPassword()));
        userOauthFeign.bindOauth(userOauthReq);
        */

        // 密码会过期或者需要记录用户历史密码，单独设计表存储（二选一）
        SaveNewPasswordReq req = new SaveNewPasswordReq();
        req.setUserId(userId);
        req.setPassword(PassWordUtil.md5(assignUserReq.getPassword()));
        userPasswordFeign.saveNewPassword(req);

        // 保存用户关联的部门（sys_user_dept）
        if (assignUserReq.getDeptId() != null) {
            SysUserAssignDeptReq assignDeptReq = new SysUserAssignDeptReq();
            assignDeptReq.setUserId(userId);
            assignDeptReq.setDeptIds(Collections.singleton(assignUserReq.getDeptId()));
            sysDeptFeign.assignDept(assignDeptReq);
        }

        return true;
    }

    @OperationLog(title = "用户信息更新", businessType = BusinessType.UPDATE)
    @RequirePermissions("system:sysUser:update")
    @PostMapping("/update")
    public Boolean update(@RequestBody @Valid UserUpdateReq userUpdateReq) {
        Integer userId = userUpdateReq.getId();

        List<UserOauthResp> userOauthRespList = userOauthFeign.listByUserIds(Collections.singletonList(userId));
        Map<UserOauthEnum.IdentityType, String> identityTypeIdentifierMap = userOauthRespList.stream()
            .collect(Collectors.toMap(v -> UserOauthEnum.IdentityType.of(v.getIdentityType()), UserOauthResp::getIdentifier));
        String mobileDB = identityTypeIdentifierMap.get(UserOauthEnum.IdentityType.MOBILE);
        String mobile = userUpdateReq.getMobile();
        if (!StrUtil.equals(mobileDB, mobile)) {
            // 手机号不同才需要修改
            if (mobileDB != null) {
                // 解绑手机号
                UnBindOauthReq unBindOauthReq = new UnBindOauthReq();
                unBindOauthReq.setUserId(userId);
                unBindOauthReq.setIdentityType(UserOauthEnum.IdentityType.MOBILE);
                userOauthFeign.unBindOauth(unBindOauthReq);
            }
            // 绑定手机号
            UserOauthReq userOauthReq = new UserOauthReq();
            userOauthReq.setUserId(userId);
            userOauthReq.setIdentityType(UserOauthEnum.IdentityType.MOBILE);
            userOauthReq.setIdentifier(mobile);
            Boolean success = userOauthFeign.bindOauth(userOauthReq);
            if (!success) {
                ExceptionUtil.throwException("手机号绑定失败");
            }
        }

        String emailDB = identityTypeIdentifierMap.get(UserOauthEnum.IdentityType.EMAIL);
        String email = userUpdateReq.getEmail();
        if (!StrUtil.equals(emailDB, email)) {
            // 邮箱不同才需要修改
            if (emailDB != null) {
                // 解绑邮箱
                UnBindOauthReq unBindOauthReq = new UnBindOauthReq();
                unBindOauthReq.setUserId(userId);
                unBindOauthReq.setIdentityType(UserOauthEnum.IdentityType.EMAIL);
                userOauthFeign.unBindOauth(unBindOauthReq);
            }
            // 绑定邮箱
            UserOauthReq userOauthReq = new UserOauthReq();
            userOauthReq.setUserId(userId);
            userOauthReq.setIdentityType(UserOauthEnum.IdentityType.EMAIL);
            userOauthReq.setIdentifier(email);
            Boolean success = userOauthFeign.bindOauth(userOauthReq);
            if (!success) {
                ExceptionUtil.throwException("邮箱绑定失败");
            }
        }

        UserInfoResp userInfoResp = userInfoFeign.getById(userId);
        if (!(StrUtil.equals(userInfoResp.getNickname(), userUpdateReq.getNickname())
            && StrUtil.equals(userInfoResp.getAvatar(), userUpdateReq.getAvatar()))) {
            // 昵称或头像不同才需要修改
            UpdateNicknameAvatarReq updateNicknameAvatarReq = new UpdateNicknameAvatarReq();
            updateNicknameAvatarReq.setUserId(userId);
            updateNicknameAvatarReq.setNickname(userUpdateReq.getNickname());
            updateNicknameAvatarReq.setAvatar(userUpdateReq.getAvatar());
            userInfoFeign.updateNicknameAvatar(updateNicknameAvatarReq);
        }

        // 用户关联部门全量覆盖（deptId 为 null 表示不修改部门）
        Integer deptId = userUpdateReq.getDeptId();
        if (userUpdateReq.getId() != null && deptId != null) {
            SysUserAssignDeptReq assignDeptReq = new SysUserAssignDeptReq();
            assignDeptReq.setUserId(userUpdateReq.getId());
            assignDeptReq.setDeptIds(Collections.singleton(deptId));
            sysDeptFeign.assignDept(assignDeptReq);
        }
        return true;
    }

    @OperationLog(title = "用户信息导出", businessType = BusinessType.EXPORT, isSaveResponseData = false)
    @RequirePermissions("system:sysUser:export")
    @GetMapping("/export")
    public void export(HttpServletResponse response, String username, String nickname, String email, String mobile, String sex,
        String status, Integer deptId, String createTimeStart, String createTimeEnd,
        String updateTimeStart, String updateTimeEnd) {
        // 账号、手机号、邮箱精确匹配 -> 用户ID
        Integer userId = null;
        if (StrUtil.isNotBlank(username)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.USERNAME, username);
            if (userOauthResp == null) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            userId = userOauthResp.getUserId();
        }
        if (StrUtil.isNotBlank(mobile)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.MOBILE, mobile);
            if (userOauthResp == null) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            if (userId != null && !userOauthResp.getUserId().equals(userId)) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            userId = userOauthResp.getUserId();
        }
        if (StrUtil.isNotBlank(email)) {
            UserOauthResp userOauthResp = userOauthFeign.selectOauth(UserOauthEnum.IdentityType.EMAIL, email);
            if (userOauthResp == null) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            if (userId != null && !userOauthResp.getUserId().equals(userId)) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            userId = userOauthResp.getUserId();
        }

        // 按部门筛选用户（sys_user_dept）
        Set<Integer> userIdSet = null;
        if (userId != null) {
            userIdSet = new HashSet<>();
            userIdSet.add(userId);
        }
        if (deptId != null) {
            Set<Integer> deptUserIdSet = sysDeptFeign.listUserIdByDeptId(deptId);
            if (CollectionUtils.isEmpty(deptUserIdSet)) {
                ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
                return;
            }
            if (userIdSet == null) {
                userIdSet = deptUserIdSet;
            } else {
                userIdSet.retainAll(deptUserIdSet);
            }
        }
        if (userIdSet != null && userIdSet.isEmpty()) {
            ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
            return;
        }

        List<UserInfoResp> listResp =
            userInfoFeign.list(userIdSet, nickname, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);
        if (CollectionUtils.isEmpty(listResp)) {
            ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, Collections.emptyList());
            return;
        }

        List<Integer> userIds = listResp.stream().map(UserInfoResp::getId).collect(Collectors.toList());
        List<UserOauthResp> userOauthRespList = userOauthFeign.listByUserIds(userIds);
        Map<String, String> userIdIdentityTypeIdentifierMap = userOauthRespList.stream().collect(Collectors
                .toMap(v -> v.getUserId() + "_" + UserOauthEnum.IdentityType.of(v.getIdentityType()), UserOauthResp::getIdentifier));

        List<SysUserExcel> excelList = listResp.stream().map(v -> {
            SysUserExcel sysUserExcel = new SysUserExcel();
            sysUserExcel.setId(v.getId());
            sysUserExcel.setUsername(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.USERNAME));
            sysUserExcel.setNickname(v.getNickname());
            sysUserExcel.setEmail(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.EMAIL));
            sysUserExcel.setMobile(userIdIdentityTypeIdentifierMap.get(v.getId() + "_" + UserOauthEnum.IdentityType.MOBILE));
            sysUserExcel.setAvatar(v.getAvatar());
            return sysUserExcel;
        }).collect(Collectors.toList());

        ExcelUtil.write2httpResponse(response, "用户信息", SysUserExcel.class, excelList);
    }

    @RequirePermissions("system:sysUser:query")
    @GetMapping("/listRoleByUserId")
    public List<SysRoleResp> listRoleByUserId(@NotNull Integer userId) {
        return sysRoleFeign.listByUserId(userId);
    }

    @RequirePermissions("system:sysUser:assignRole")
    @PostMapping("/assignRole")
    Boolean assignRole(@RequestBody SysUserAssignRoleReq req){
        return sysRoleFeign.assignRole(req);
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping(value = "/getInfo")
    public SysUserInfoResp getInfo() {
        Integer userId = HeaderContextUtil.currentUserIdInt();

        UserInfoResp userInfoResp = userInfoFeign.getById(userId);
        if (userInfoResp == null) {
            ExceptionUtil.throwException("用户不存在");
        }
        SysUserInfoResp.User user = new SysUserInfoResp.User();
        user.setId(userInfoResp.getId());
        // user.setAccount(userInfoResp.getAccount());
        user.setNickname(userInfoResp.getNickname());
        // user.setEmail(userInfoResp.getEmail());
        // user.setPhonenumber(userInfoResp.getPhonenumber());
        // user.setSex(userInfoResp.getSex());
        user.setAvatar(userInfoResp.getAvatar());
        // user.setStatus(userInfoResp.getStatus());
        Set<Integer> deptIds = sysDeptFeign.listDeptIdByUserId(userId);
        if (deptIds == null) {
            deptIds = Collections.emptySet();
        }
        user.setDeptId(deptIds.isEmpty() ? null : deptIds.iterator().next());
        // user.setUserRemark(userInfoResp.getUserRemark());

        Set<String> permissions = sysRoleFeign.permissionsByUserId(userId);
        return new SysUserInfoResp().setUser(user).setPermissions(permissions);
    }

    /**
     * 个人中心-获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping(value = "/profile")
    public SysUserInfoResp profile() {
        // Integer userId = HeaderContextUtil.currentUserIdInt();
        // return sysUserFeign.getInfo(userId);
        return null;
    }

    /**
     * 个人中心-修改用户信息
     *
     * @return 用户信息
     */
    @PostMapping(value = "/updateProfile")
    public SysUserInfoResp updateProfile() {
        // Integer userId = HeaderContextUtil.currentUserIdInt();
        // return sysUserFeign.getInfo(userId);
        return null;
    }

    /**
     * 个人中心-修改密码
     *
     * @return 用户信息
     */
    @PostMapping(value = "/updatePassword")
    public SysUserInfoResp updatePassword() {
        // Integer userId = HeaderContextUtil.currentUserIdInt();
        // return sysUserFeign.getInfo(userId);
        return null;
    }

}
