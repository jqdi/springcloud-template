package com.company.system.api.interfaces;


import com.company.system.api.request.SysRoleGrantMenuReq;
import com.company.system.api.request.SysRoleReq;
import com.company.common.response.PageResp;
import com.company.system.api.request.SysUserAssignRoleReq;
import com.company.system.api.response.SysRoleResp;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

public interface SysRoleApi {

	@GetMapping("/page")
	PageResp<SysRoleResp> page(@RequestParam(value = "current") Long current, @RequestParam(value = "size") Long size, @RequestParam(value = "roleName", required = false) String roleName, @RequestParam(value = "roleKey", required = false) String roleKey, @RequestParam(value = "roleSort", required = false) Integer roleSort, @RequestParam(value = "dataScope", required = false) String dataScope, @RequestParam(value = "status", required = false) Integer status, @RequestParam(value = "roleRemark", required = false) String roleRemark, @RequestParam(value = "createTimeStart", required = false) String createTimeStart, @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd, @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart, @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

	@GetMapping("/list")
	List<SysRoleResp> list(@RequestParam(value = "roleName", required = false) String roleName, @RequestParam(value = "roleKey", required = false) String roleKey, @RequestParam(value = "roleSort", required = false) Integer roleSort, @RequestParam(value = "dataScope", required = false) String dataScope, @RequestParam(value = "status", required = false) Integer status, @RequestParam(value = "roleRemark", required = false) String roleRemark, @RequestParam(value = "createTimeStart", required = false) String createTimeStart, @RequestParam(value = "createTimeEnd", required = false) String createTimeEnd, @RequestParam(value = "updateTimeStart", required = false) String updateTimeStart, @RequestParam(value = "updateTimeEnd", required = false) String updateTimeEnd);

	@GetMapping("/query")
	SysRoleResp query(@RequestParam("id") Integer id);

	@PostMapping("/save")
	Boolean save(@RequestBody SysRoleReq sysRoleReq);

	@PostMapping("/update")
	Boolean update(@RequestBody SysRoleReq sysRoleReq);

	@PostMapping("/remove")
	Boolean remove(@RequestBody List<Integer> idList);

	@PostMapping("/grantMenu")
	Boolean grantMenu(@RequestBody SysRoleGrantMenuReq req);

    @GetMapping("/permissionsByUserId")
    Set<String> permissionsByUserId(@RequestParam("userId") Integer userId);

    @GetMapping("/listRoleIdByUserId")
    Set<Integer> listRoleIdByUserId(@RequestParam("userId") Integer userId);

    @GetMapping("/hasPermission")
    Boolean hasPermission(@RequestParam("userId") Integer userId, @RequestParam("permission") String permission);

    @PostMapping("/assignRole")
    Boolean assignRole(@RequestBody SysUserAssignRoleReq req);
}
