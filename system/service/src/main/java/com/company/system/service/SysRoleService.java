package com.company.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.system.entity.SysRole;
import com.company.system.mapper.SysRoleMapper;
import com.company.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysRoleService extends ServiceImpl<SysRoleMapper, SysRole>
        implements IService<SysRole> {

    private final SysUserRoleMapper sysUserRoleMapper;

    public Set<Integer> listRolesByUserId(Integer userId) {
        return sysUserRoleMapper.listRoleIdByUserId(userId);
    }

    public boolean hasRole(Integer userId, String roleKey) {
        return sysUserRoleMapper.countByUserIdRoleKey(userId, roleKey) > 0;
    }

}
