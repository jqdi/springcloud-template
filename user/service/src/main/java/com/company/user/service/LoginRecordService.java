package com.company.user.service;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.user.entity.LoginRecord;
import com.company.user.mapper.user.LoginRecordMapper;

@Service
public class LoginRecordService extends ServiceImpl<LoginRecordMapper, LoginRecord>
		implements IService<LoginRecord> {

}
