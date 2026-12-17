package com.library.service;

import com.library.entity.Admin;

public interface AdminService {
    Admin login(String username, String password);
    boolean updatePwd(String id, String newPwd);
}