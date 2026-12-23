package com.company.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.framework.util.PropertyUtils;
import com.company.system.dto.MenuTreeNode;
import com.company.system.entity.SysMenu;
import com.company.system.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu>
		implements IService<SysMenu> {

	public Set<String> listPermsByMenuIds(Set<Integer> menuIds) {
		return baseMapper.listPermsByMenuIds(menuIds);
	}

    public List<SysMenu> getByUserId(Integer userId) {
        return baseMapper.selectByUserId(userId);
    }

    public List<SysMenu> listByUserId(Integer userId, boolean isAdmin) {
        List<SysMenu> menuList;
        if (isAdmin) {
            menuList = baseMapper.selectAllOn();
        } else {
            menuList = baseMapper.selectByUserId(userId);
        }
        return menuList;
    }

}
