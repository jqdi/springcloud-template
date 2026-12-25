package com.company.system.controller;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.validation.constraints.NotNull;

import cn.hutool.core.collection.CollUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.company.common.response.PageResp;
import com.company.framework.util.PropertyUtils;
import com.company.system.api.interfaces.SysMenuApi;
import com.company.system.api.request.SysMenuReq;
import com.company.system.api.response.SysMenuResp;
import com.company.system.entity.SysMenu;
import com.company.system.service.SysMenuService;
import com.company.system.service.SysUserRoleService;

@RestController
@RequestMapping("/sysMenu")
public class SysMenuController implements SysMenuApi {

	@Autowired
	private SysMenuService sysMenuService;
	@Autowired
	private SysUserRoleService sysUserRoleService;

	private QueryWrapper<SysMenu> toQueryWrapper(Integer parentId, String menuName, String menuType, Integer status,
												 Integer visible, String perms, String createTimeStart, String createTimeEnd) {
		QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();
		if (parentId != null) {
			queryWrapper.eq("parent_id", parentId);
		}
		if (StringUtils.isNotBlank(menuName)) {
			queryWrapper.like("menu_name", menuName);
		}
        if (StringUtils.isNotBlank(menuType)) {
            queryWrapper.eq("menu_type", menuType);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
		if (visible != null) {
			queryWrapper.eq("visible", visible);
		}
		if (StringUtils.isNotBlank(perms)) {
			queryWrapper.like("perms", perms);
		}
        if (StringUtils.isNotBlank(createTimeStart)) {
            queryWrapper.ge("create_time", createTimeStart + " 00:00:00");
        }
        if (StringUtils.isNotBlank(createTimeEnd)) {
            queryWrapper.le("create_time", createTimeEnd + " 23:59:59");
        }
		return queryWrapper;
	}

	@Override
	public PageResp<SysMenuResp> page(Long current, Long size, Integer parentId, String menuName,
											  String menuType, Integer status, Integer visible, String perms,
											  String createTimeStart, String createTimeEnd) {
		QueryWrapper<SysMenu> queryWrapper = toQueryWrapper(parentId, menuName, menuType, status, visible, perms,
				createTimeStart, createTimeEnd);

		long count = sysMenuService.count(queryWrapper);

		queryWrapper.orderByDesc("id");
		List<SysMenu> list = sysMenuService.list(PageDTO.of(current, size), queryWrapper);

		List<SysMenuResp> respList = PropertyUtils.copyArrayProperties(list, SysMenuResp.class);
		return PageResp.of(count, respList);
	}

	@Override
	public List<SysMenuResp> list(Integer parentId, String menuName, Integer orderNum, String menuType,
										  Integer status, Integer visible, String perms,
										  String createTimeStart, String createTimeEnd) {
		QueryWrapper<SysMenu> queryWrapper = toQueryWrapper(parentId, menuName, menuType, status, visible, perms,
				createTimeStart, createTimeEnd);

		queryWrapper.orderByDesc("id");
		List<SysMenu> list = sysMenuService.list(queryWrapper);

		List<SysMenuResp> respList = PropertyUtils.copyArrayProperties(list, SysMenuResp.class);
		return respList;
	}

	@Override
	public SysMenuResp query(@NotNull Integer id) {
		SysMenu sysMenu = sysMenuService.getById(id);
		SysMenuResp sysMenuResp = PropertyUtils.copyProperties(sysMenu, SysMenuResp.class);
		return sysMenuResp;
	}

	@Override
	public Boolean save(@RequestBody SysMenuReq sysMenuReq) {
		SysMenu sysMenu = PropertyUtils.copyProperties(sysMenuReq, SysMenu.class);
		boolean success = sysMenuService.save(sysMenu);
		return success;
	}

	@Override
	public Boolean update(@RequestBody SysMenuReq sysMenuReq) {
		SysMenu sysMenu = PropertyUtils.copyProperties(sysMenuReq, SysMenu.class);
		boolean success = sysMenuService.updateById(sysMenu);
		return success;
	}

	@Override
	public Boolean remove(@RequestBody List<Integer> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return true;
        }
		boolean success = sysMenuService.removeByIds(idList);
		return success;
	}

    @Override
    public List<SysMenuResp> listByUserId(@NotNull Integer userId) {
        Set<Integer> roleIds = sysUserRoleService.listRoleIdByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        List<SysMenu> sysMenus = sysMenuService.listByRoleIds(roleIds);
        return PropertyUtils.copyArrayProperties(sysMenus, SysMenuResp.class);
    }

    @Override
    public List<SysMenuResp> listByRoleId(@NotNull Integer roleId) {
        List<SysMenu> sysMenus = sysMenuService.listByRoleIds(Collections.singleton(roleId));
        return PropertyUtils.copyArrayProperties(sysMenus, SysMenuResp.class);
    }
}
