package com.library.service;

import com.library.entity.BorrowRecord;
import java.util.List;

public interface BorrowRecordService {
    List<BorrowRecord> listBorrow(int offset, int limit);

    int countBorrow();

    int countOverdue();

    int countBorrowing();

    boolean returnBook(String readerId, String bookId);

    void addBorrow(BorrowRecord borrowRecord);

    void deleteBorrow(Integer id);

    BorrowRecord getBorrowById(Integer id);

    // 新增：根据ID还书
    void returnBookById(Integer id);
}