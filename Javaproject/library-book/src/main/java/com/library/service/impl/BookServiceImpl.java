package com.library.service.impl;

import com.library.entity.Book;
import com.library.mapper.BookMapper;
import com.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<Book> listBook(String bookName, String author, String publisher, String bookType, String isbn, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return bookMapper.listBook(bookName, author, publisher, bookType, isbn, offset, pageSize);
    }

    @Override
    public int countBook(String bookName, String author, String publisher, String bookType, String isbn) {
        return bookMapper.countBook(bookName, author, publisher, bookType, isbn);
    }

    @Override
    public void addBook(Book book) {
        bookMapper.addBook(book);
    }

    @Override
    public Book getById(Integer id) {
        return bookMapper.selectById(id);
    }

    @Override
    public void updateBook(Book book) {
        bookMapper.updateBook(book);
    }

    @Override
    public void deleteBookById(Integer id) {
        bookMapper.deleteBook(id);
    }

    @Override
    public int countBorrowByBookId(Integer bookId) {
        return bookMapper.countBorrowByBookId(bookId);
    }
    @Override
    public boolean checkIsbnExists(String isbn) {
        Book book = bookMapper.getBookByIsbn(isbn);
        return book != null;
    }
}