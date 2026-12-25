package com.company.system.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.system.constant.Constants;
import com.company.system.entity.SysMenu;
import com.company.system.entity.SysRole;
import com.company.system.mapper.SysMenuMapper;

import cn.hutool.core.collection.CollUtil;

@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> implements IService<SysMenu> {

    @Autowired
    private SysRoleMenuService sysRoleMenuService;
    @Autowired
    private SysRoleService sysRoleService;

    public List<SysMenu> listByRoleIds(Set<Integer> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        List<SysRole> sysRoles = sysRoleService.listByIds(roleIds);
        boolean isAdmin = sysRoles.stream().anyMatch(sysRole -> sysRole.getRoleKey().equals(Constants.SUPER_ROLE));
        if (isAdmin) {
            return baseMapper.selectAllOn();
        }
        Set<Integer> menuIds = sysRoleMenuService.listMenuIdByRoleIds(roleIds);
        if (CollUtil.isEmpty(menuIds)) {
            return Collections.emptyList();
        }
        return listByIds(menuIds);
    }

}
