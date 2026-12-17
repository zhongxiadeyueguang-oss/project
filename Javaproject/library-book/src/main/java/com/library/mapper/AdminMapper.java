package com.library.mapper;

import com.library.entity.Admin;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper {
    Admin login(@Param("username") String username, @Param("password") String password);
    int updatePwd(@Param("id") String id, @Param("newPwd") String newPwd);
}