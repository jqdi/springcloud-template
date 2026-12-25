package com.company.system.controller;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import com.company.system.api.request.SysUserAssignRoleReq;
import com.company.system.api.response.SysMenuResp;
import com.company.system.constant.Constants;
import com.company.system.entity.SysMenu;
import com.company.system.service.SysMenuService;
import com.company.system.service.SysUserRoleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.google.common.collect.Sets;

import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.interfaces.SysRoleApi;
import com.company.system.api.request.SysRoleGrantMenuReq;
import com.company.system.api.request.SysRoleReq;
import com.company.system.api.response.SysRoleResp;
import com.company.system.entity.SysRole;
import com.company.system.service.SysRoleMenuService;
import com.company.system.service.SysRoleService;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/sysRole")
public class SysRoleController implements SysRoleApi {

	@Autowired
	private SysRoleService sysRoleService;
    @Autowired
    private SysUserRoleService sysUserRoleService;
	@Autowired
	private SysRoleMenuService sysRoleMenuService;
	@Autowired
	private SysMenuService sysMenuService;

	private QueryWrapper<SysRole> toQueryWrapper(String roleName, String roleKey, Integer roleSort, String dataScope, Integer status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
		if (StringUtils.isNotBlank(roleName)) {
			queryWrapper.like("role_name", roleName);
		}
		if (StringUtils.isNotBlank(roleKey)) {
			queryWrapper.like("role_key", roleKey);
		}
		if (roleSort != null) {
			queryWrapper.eq("role_sort", roleSort);
		}
        if (StringUtils.isNotBlank(dataScope)) {
            queryWrapper.eq("data_scope", dataScope);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
		if (StringUtils.isNotBlank(roleRemark)) {
			queryWrapper.like("role_remark", roleRemark);
		}
        if (StringUtils.isNotBlank(createTimeStart)) {
            queryWrapper.ge("create_time", createTimeStart + " 00:00:00");
        }
        if (StringUtils.isNotBlank(createTimeEnd)) {
            queryWrapper.le("create_time", createTimeEnd + " 23:59:59");
        }
        if (StringUtils.isNotBlank(updateTimeStart)) {
            queryWrapper.ge("update_time", updateTimeStart + " 00:00:00");
        }
        if (StringUtils.isNotBlank(updateTimeEnd)) {
            queryWrapper.le("update_time", updateTimeEnd + " 23:59:59");
        }
		return queryWrapper;
	}

	@Override
	public PageResp<SysRoleResp> page(Long current, Long size, String roleName, String roleKey, Integer roleSort, String dataScope, Integer status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<SysRole> queryWrapper = toQueryWrapper(roleName, roleKey, roleSort, dataScope, status, roleRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		long count = sysRoleService.count(queryWrapper);

		queryWrapper.orderByDesc("id");
		List<SysRole> list = sysRoleService.list(PageDTO.of(current, size), queryWrapper);

		List<SysRoleResp> respList = PropertyUtils.copyArrayProperties(list, SysRoleResp.class);
		return PageResp.of(count, respList);
	}

	@Override
	public List<SysRoleResp> list(String roleName, String roleKey, Integer roleSort, String dataScope, Integer status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<SysRole> queryWrapper = toQueryWrapper(roleName, roleKey, roleSort, dataScope, status, roleRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		queryWrapper.orderByDesc("id");
		List<SysRole> list = sysRoleService.list(queryWrapper);

		List<SysRoleResp> respList = PropertyUtils.copyArrayProperties(list, SysRoleResp.class);
		return respList;
	}

	@Override
	public SysRoleResp query(@NotNull Integer id) {
		SysRole sysRole = sysRoleService.getById(id);
		if (sysRole == null) {
			return null;
		}
		SysRoleResp sysRoleResp = PropertyUtils.copyProperties(sysRole, SysRoleResp.class);

		Set<Integer> menuIds = sysRoleMenuService.listMenuIdByRoleIds(Sets.newHashSet(id));
		sysRoleResp.setMenuIds(menuIds);

		return sysRoleResp;
	}

	@Override
	public Boolean save(@RequestBody SysRoleReq sysRoleReq) {
		SysRole sysRole = PropertyUtils.copyProperties(sysRoleReq, SysRole.class);
		boolean success = sysRoleService.save(sysRole);

		return success;
	}

	@Override
	public Boolean update(@RequestBody SysRoleReq sysRoleReq) {
		SysRole sysRole = PropertyUtils.copyProperties(sysRoleReq, SysRole.class);
		boolean success = sysRoleService.updateById(sysRole);

		return success;
	}

	@Override
	public Boolean remove(@RequestBody List<Integer> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return true;
        }
		boolean success = sysRoleService.removeByIds(idList);
		return success;
	}

    @Override
	public Boolean grantMenu(@RequestBody SysRoleGrantMenuReq req) {
		sysRoleMenuService.grantMenu(req.getRoleId(), req.getMenuIds());
		return true;
	}

	@Override
    public Set<String> permissionsByUserId(@NotNull Integer userId) {
        Set<Integer> roleIds = sysUserRoleService.listRoleIdByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptySet();
        }

        Set<String> permissions = new HashSet<>();
        List<SysRole> sysRoles = sysRoleService.listByIds(roleIds);
        boolean isAdmin = sysRoles.stream().anyMatch(sysRole -> sysRole.getRoleKey().equals(Constants.SUPER_ROLE));
        if (isAdmin) {
            permissions.add("*:*:*");
            return permissions;
        }

        List<SysMenu> menuList = sysMenuService.listByRoleIds(roleIds);
        menuList.forEach(v -> {
            if (StringUtils.isNotBlank(v.getPerms())) {
                permissions.addAll(Arrays.asList(v.getPerms().trim().split(",")));
            }
        });
        return permissions;
	}

    @Override
    public Boolean hasPermission(@NotNull Integer userId, @NotNull String permission) {
        Set<Integer> roleIds = sysUserRoleService.listRoleIdByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return false;
        }
        List<SysMenu> sysMenus = sysMenuService.listByRoleIds(roleIds);
        if (CollectionUtils.isEmpty(sysMenus)) {
            return false;
        }
        Set<String> permsSet = sysMenus.stream().map(SysMenu::getPerms).collect(Collectors.toSet());
        // perms 字段可能是逗号分隔的多个权限，逐个匹配
        for (String perms : permsSet) {
            if (StringUtils.isBlank(perms)) {
                continue;
            }
            for (String perm : perms.split(",")) {
                if (permission.equals(perm.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<SysRoleResp> listByUserId(@NotNull Integer userId) {
        Set<Integer> roleIds = sysUserRoleService.listRoleIdByUserId(userId);
        if (CollectionUtils.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        List<SysRole> sysRoles = sysRoleService.listByIds(roleIds);
        return PropertyUtils.copyArrayProperties(sysRoles, SysRoleResp.class);
    }

    @Override
    public Boolean assignRole(@RequestBody SysUserAssignRoleReq req) {
        sysUserRoleService.assignRole(req.getUserId(), req.getRoleIds());
        return true;
    }
}
