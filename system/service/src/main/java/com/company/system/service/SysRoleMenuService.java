package com.company.system.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.system.entity.SysRoleMenu;
import com.company.system.mapper.SysMenuMapper;
import com.company.system.mapper.SysRoleMenuMapper;
import com.google.common.collect.Sets;

import cn.hutool.core.collection.CollUtil;

@Service
public class SysRoleMenuService extends ServiceImpl<SysRoleMenuMapper, SysRoleMenu>
		implements IService<SysRoleMenu> {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    public Set<Integer> listMenuIdByRoleIds(Set<Integer> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Sets.newHashSet();
        }
        return baseMapper.listMenuIdByRoleIds(roleIds);
    }

	@Transactional(rollbackFor = Exception.class)
	public void grantMenu(Integer roleId, Set<Integer> menuIds) {
		if (roleId == null || menuIds == null) {
			return;
		}
		Set<Integer> oldMenuIds = this.listMenuIdByRoleIds(Sets.newHashSet(roleId));
		Set<Integer> menuIdsToDel = oldMenuIds.stream().filter(v -> !menuIds.contains(v)).collect(Collectors.toSet());
		this.revoke(roleId, menuIdsToDel);
		Set<Integer> menuIdsToAdd = menuIds.stream().filter(v -> !oldMenuIds.contains(v)).collect(Collectors.toSet());
		this.grant(roleId, menuIdsToAdd);
	}

	private void grant(Integer roleId, Set<Integer> menuIds) {
		if (roleId == null || CollUtil.isEmpty(menuIds)) {
			return;
		}
		baseMapper.grant(roleId, menuIds);
	}

    private void revoke(Integer roleId, Set<Integer> menuIds) {
        if (roleId == null || CollUtil.isEmpty(menuIds)) {
            return;
        }
		baseMapper.revoke(roleId, menuIds);
	}

}