package com.library.service;

import com.library.entity.Reader;
import java.util.List;

public interface ReaderService {
    List<Reader> listReader(String id, String realName, Integer status, int pageNum, int pageSize);
    int countReader(String id, String realName, Integer status);
    void addReader(Reader reader);
    void deleteReaderById(String id);
    Reader getById(String id);
    void updateReader(Reader reader);

    // 读者登录
    Reader login(String readerId, String password);
    // 修改密码
    boolean updatePwd(String id, String newPwd);
    // 根据账号查询
    Reader selectByUsername(String username);
    // 判断读者是否有未归还图书
    int countBorrowByReaderId(String readerId);
    // 校验身份证是否存在
    Reader selectByIdCard(String id);
}