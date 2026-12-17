package com.library.service.impl;

import com.library.entity.BorrowRecord;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.BorrowRecordService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    private final BorrowRecordMapper borrowRecordMapper;

    public BorrowRecordServiceImpl(BorrowRecordMapper borrowRecordMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    public List<BorrowRecord> listBorrow(int offset, int limit) {
        return borrowRecordMapper.listBorrow(offset, limit);
    }

    @Override
    public int countBorrow() {
        return borrowRecordMapper.countBorrow();
    }

    @Override
    public int countOverdue() {
        Map<String, Object> params = new HashMap<>();
        return borrowRecordMapper.countOverdue(params);
    }

    @Override
    public int countBorrowing() {
        return borrowRecordMapper.countBorrowing();
    }

    @Override
    public boolean returnBook(String readerId, String bookId) {
        BorrowRecord record = borrowRecordMapper.getBorrowByReaderAndBook(readerId, bookId);
        if (record == null || record.getBrStatus() != 1) {
            return false;
        }
        borrowRecordMapper.returnBook(record.getId());
        return true;
    }

    @Override
    public void addBorrow(BorrowRecord borrowRecord) {
        borrowRecordMapper.addBorrow(borrowRecord);
    }

    @Override
    public void deleteBorrow(Integer id) {
        borrowRecordMapper.deleteBorrow(id);
    }

    @Override
    public BorrowRecord getBorrowById(Integer id) {
        return borrowRecordMapper.getBorrowById(id);
    }

    // 实现根据ID还书
    @Override
    public void returnBookById(Integer id) {
        borrowRecordMapper.returnBookById(id);
    }
}