package com.library.mapper;

import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface BorrowRecordMapper {

    List<BorrowRecord> listBorrow(@Param("offset") int offset, @Param("limit") int limit);
    int countBorrow();
    int countOverdue(@Param("params") Map<String, Object> params);
    int countBorrowing();
    int returnBook(@Param("id") Integer id);
    int addBorrow(BorrowRecord borrowRecord);
    BorrowRecord getBorrowById(@Param("id") Integer id);
    BorrowRecord getBorrowByReaderAndBook(@Param("readerId") String readerId, @Param("bookId") String bookId);
    void deleteBorrow(Integer id);
    int returnBookById(@Param("id") Integer id);

    // 新增：根据读者ID查询借阅记录
    List<BorrowRecord> selectByReaderId(@Param("readerId") String readerId);
    // 新增：统计当前读者在借数量
    int countBorrowingByReader(@Param("readerId") String readerId);
    // 新增：统计当前读者逾期数量
    int countOverdueByReader(@Param("readerId") String readerId, @Param("now") java.util.Date now);
    // 分页查询当前读者借阅记录
    List<BorrowRecord> listByReaderId(@Param("readerId") String readerId,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    // 统计当前读者借阅总条数
    int countByReaderId(@Param("readerId") String readerId);
}