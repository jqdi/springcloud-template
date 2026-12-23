package com.company.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.system.entity.SysUserDept;
import com.company.system.mapper.SysUserDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysUserDeptService extends ServiceImpl<SysUserDeptMapper, SysUserDept> implements IService<SysUserDept> {

    /**
     * 查询用户关联的部门ID
     */
    public Set<Integer> listDeptIdByUserId(Integer userId) {
        return baseMapper.listDeptIdByUserId(userId);
    }

    /**
     * 查询部门关联的用户ID
     */
    public Set<Integer> listUserIdByDeptId(Integer deptId) {
        return baseMapper.listUserIdByDeptId(deptId);
    }

    /**
     * 批量查询用户关联的部门ID
     */
    public Map<Integer, Set<Integer>> mapDeptIdsByUserIds(Collection<Integer> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<SysUserDept> list = this.list(new QueryWrapper<SysUserDept>().in("user_id", userIds));

        return list.stream().collect(Collectors.groupingBy(SysUserDept::getUserId, HashMap::new,
            Collectors.mapping(SysUserDept::getDeptId, Collectors.toSet())));
    }

    /**
     * 全量覆盖用户关联的部门（增量对比，只增删差异部分）
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignDept(Integer userId, Set<Integer> deptIds) {
        if (userId == null || deptIds == null) {
            return;
        }
        Set<Integer> oldDeptIdSet = this.listDeptIdByUserId(userId);
        Set<Integer> deptIdsToDel = oldDeptIdSet.stream().filter(v -> !deptIds.contains(v)).collect(Collectors.toSet());
        if (!deptIdsToDel.isEmpty()) {
            baseMapper.revoke(userId, deptIdsToDel);
        }
        Set<Integer> deptIdsToInsert = deptIds.stream().filter(v -> !oldDeptIdSet.contains(v)).collect(Collectors.toSet());
        if (!deptIdsToInsert.isEmpty()) {
            baseMapper.grant(userId, deptIdsToInsert);
        }
    }

}
