package com.library.service;

import com.library.entity.Book;
import java.util.List;

public interface BookService {
    List<Book> listBook(String bookName, String author, String publisher, String bookType,String isbn, int pageNum, int pageSize);
    int countBook(String bookName, String author, String publisher, String bookType, String isbn);
    void addBook(Book book);
    Book getById(Integer id);
    void updateBook(Book book);
    void deleteBookById(Integer id);
    int countBorrowByBookId(Integer bookId);
    boolean checkIsbnExists(String isbn);
}