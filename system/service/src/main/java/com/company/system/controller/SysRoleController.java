package com.company.system.controller;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.company.system.api.request.SysUserAssignRoleReq;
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

	private QueryWrapper<SysRole> toQueryWrapper(String roleName, String roleKey, Integer roleSort, String dataScope, String status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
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
        if (StringUtils.isNotBlank(status)) {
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
	public PageResp<SysRoleResp> page(Long current, Long size, String roleName, String roleKey, Integer roleSort, String dataScope, String status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<SysRole> queryWrapper = toQueryWrapper(roleName, roleKey, roleSort, dataScope, status, roleRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		long count = sysRoleService.count(queryWrapper);

		queryWrapper.orderByDesc("id");
		List<SysRole> list = sysRoleService.list(PageDTO.of(current, size), queryWrapper);

		List<SysRoleResp> respList = PropertyUtils.copyArrayProperties(list, SysRoleResp.class);
		return PageResp.of(count, respList);
	}

	@Override
	public List<SysRoleResp> list(String roleName, String roleKey, Integer roleSort, String dataScope, String status, String roleRemark, String createTimeStart, String createTimeEnd, String updateTimeStart, String updateTimeEnd) {
		QueryWrapper<SysRole> queryWrapper = toQueryWrapper(roleName, roleKey, roleSort, dataScope, status, roleRemark, createTimeStart, createTimeEnd, updateTimeStart, updateTimeEnd);

		queryWrapper.orderByDesc("id");
		List<SysRole> list = sysRoleService.list(queryWrapper);

		List<SysRoleResp> respList = PropertyUtils.copyArrayProperties(list, SysRoleResp.class);
		return respList;
	}

	@Override
	public SysRoleResp query(Integer id) {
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
	public Boolean save(SysRoleReq sysRoleReq) {
		SysRole sysRole = PropertyUtils.copyProperties(sysRoleReq, SysRole.class);
		boolean success = sysRoleService.save(sysRole);

		return success;
	}

	@Override
	public Boolean update(SysRoleReq sysRoleReq) {
		SysRole sysRole = PropertyUtils.copyProperties(sysRoleReq, SysRole.class);
		boolean success = sysRoleService.updateById(sysRole);

		return success;
	}

	@Override
	public Boolean remove(List<Integer> idList) {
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
    public Set<String> permissionsByUserId(Integer userId) {
        Set<String> permissions = new HashSet<>();
        boolean isAdmin = sysRoleService.hasRole(userId, Constants.SUPER_ROLE);
        if (isAdmin) {
            permissions.add("*:*:*");
        } else {
            List<SysMenu> menuList = sysMenuService.getByUserId(userId);
            menuList.forEach(v -> {
                if (StringUtils.isNotBlank(v.getPerms())) {
                    permissions.addAll(Arrays.asList(v.getPerms().trim().split(",")));
                }
            });
        }
		return permissions;
	}

    @Override
    public Set<Integer> listRoleIdByUserId(Integer userId) {
        Set<Integer> roleIds = sysUserRoleService.listRoleIdByUserId(userId);
        return roleIds;
    }

    @Override
    public Boolean hasPermission(Integer userId, String permission) {
        Set<Integer> roleIdSet = sysUserRoleService.listRoleIdByUserId(userId);
        if (CollectionUtils.isEmpty(roleIdSet)) {
            return false;
        }

        List<SysRole> sysRoleList = sysRoleService.listByIds(roleIdSet);
        if (CollectionUtils.isEmpty(sysRoleList)) {
            return false;
        }

        // 有1个角色是超管角色，则返回有权限
        boolean isSuperRole = sysRoleList.stream()
            .anyMatch(sysRole -> Constants.SUPER_ROLE.equalsIgnoreCase(sysRole.getRoleKey()));
        if (isSuperRole) {
            return true;
        }

        Set<Integer> menuIdSet = sysRoleMenuService.listMenuIdByRoleIds(roleIdSet);
        if (CollectionUtils.isEmpty(menuIdSet)) {
            return false;
        }

        Set<String> permsSet = sysMenuService.listPermsByMenuIds(menuIdSet);
        if (CollectionUtils.isEmpty(permsSet)) {
            return false;
        }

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
    public Boolean assignRole(@RequestBody SysUserAssignRoleReq req) {
        sysUserRoleService.assignRole(req.getUserId(), req.getSysRoleIds());
        return true;
    }
}
