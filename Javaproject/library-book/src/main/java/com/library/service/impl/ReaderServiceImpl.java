package com.library.service.impl;

import com.library.entity.Reader;
import com.library.mapper.ReaderMapper;
import com.library.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReaderServiceImpl implements ReaderService {

    @Autowired
    private ReaderMapper readerMapper;

    @Override
    public List<Reader> listReader(String id, String realName, Integer status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return readerMapper.listReader(id, realName, status, offset, pageSize);
    }

    @Override
    public int countReader(String id, String realName, Integer status) {
        return readerMapper.countReader(id, realName, status);
    }

    @Override
    public void addReader(Reader reader) {
        readerMapper.addReader(reader);
    }

    @Override
    public void deleteReaderById(String id) {
        readerMapper.deleteReaderById(id);
    }

    @Override
    public Reader getById(String id) {
        return readerMapper.selectById(id);
    }

    @Override
    public void updateReader(Reader reader) {
        readerMapper.updateReader(reader);
    }

    @Override
    public Reader login(String readerId, String password) {
        return readerMapper.login(readerId, password);
    }

    @Override
    public boolean updatePwd(String id, String newPwd) {
        return readerMapper.updatePwd(id, newPwd) > 0;
    }
    @Override
    public Reader selectByUsername(String username) {
        return readerMapper.selectByUsername(username);
    }
    @Override
    public int countBorrowByReaderId(String readerId) {
        return readerMapper.countBorrowByReaderId(readerId);
    }
    @Override
    public Reader selectByIdCard(String id) {
        return readerMapper.selectByIdCard(id);
    }
}