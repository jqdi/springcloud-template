package com.company.system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.system.entity.SysMenu;

public interface SysMenuMapper extends BaseMapper<SysMenu> {

    @Select("select * from sys_menu where status = 1 order by parent_id, order_num")
    List<SysMenu> selectAllOn();
}