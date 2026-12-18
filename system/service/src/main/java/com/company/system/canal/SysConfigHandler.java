package com.company.system.canal;

import org.springframework.stereotype.Component;

import com.company.system.entity.SysConfig;

import lombok.extern.slf4j.Slf4j;
import top.javatool.canal.client.annotation.CanalTable;
import top.javatool.canal.client.handler.EntryHandler;

@Slf4j
@Component
@CanalTable(value = "sys_config") // 对应的数据库表名
public class SysConfigHandler implements EntryHandler<SysConfig> {

    @Override
    public void delete(SysConfig t) {
        log.info("删除操作: {}", t);
    }

    @Override
    public void insert(SysConfig t) {
        log.info("插入操作: {}", t);
    }

    @Override
    public void update(SysConfig before, SysConfig after) {
        log.info("更新操作，更新前: {},更新后: {}", before, after);
    }
}
