package com.library.service.impl;

import com.library.entity.Admin;
import com.library.mapper.AdminMapper;
import com.library.service.AdminService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class AdminServiceImpl implements AdminService {
    @Resource
    private AdminMapper adminMapper;

    @Override
    public Admin login(String username, String password) {
        return adminMapper.login(username,password);
    }

    @Override
    public boolean updatePwd(String id, String newPwd) {
        return adminMapper.updatePwd(id,newPwd) > 0;
    }
}