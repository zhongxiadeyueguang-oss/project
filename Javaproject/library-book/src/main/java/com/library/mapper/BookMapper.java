package com.library.mapper;

import com.library.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BookMapper {

    List<Book> listBook(@Param("bookName") String bookName,
                        @Param("author") String author,
                        @Param("publisher") String publisher,
                        @Param("bookType") String bookType,
                        @Param("isbn") String isbn,
                        @Param("offset") int offset,
                        @Param("limit") int limit);

    int countBook(@Param("bookName") String bookName,
                  @Param("author") String author,
                  @Param("publisher") String publisher,
                  @Param("bookType") String bookType,
                  @Param("isbn") String isbn);

    int addBook(Book book);

    Book getBookById(Integer id);

    int updateBook(Book book);
    int deleteBook(Integer id);
    Book selectById(Integer id);
    void deleteBookById(Integer id);

    void updateRemainStock(@Param("bookId") String bookId, @Param("num") int num);

    Book getBookByIsbn(@Param("isbn") String isbn);
    int countBorrowByBookId(@Param("bookId") Integer bookId);
}