package com.company.user.mapper.user;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.user.entity.UserPassword;

public interface UserPasswordMapper extends BaseMapper<UserPassword> {

	@Select("select * from user_password where user_id = #{userId} order by id desc limit 1")
	UserPassword selectLastByUserId(@Param("userId") Integer userId);

	@Update("update user_password set expire_login_times = expire_login_times + 1 where id = #{id}")
	Integer incrExpireLoginTimesById(@Param("id") Integer id);

}