package com.example.demo.mapper;

import com.example.demo.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * sys_user 表的数据访问接口。A 只负责登录所需的按用户名查询。
 */
@Mapper
public interface UserMapper {

    SysUser selectByUsername(@Param("username") String username);
}
