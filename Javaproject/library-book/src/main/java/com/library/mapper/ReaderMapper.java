package com.library.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.library.entity.Reader;
import java.util.List;

@Mapper
public interface ReaderMapper {

    // 分页查询读者
    List<Reader> listReader(@Param("id") String id,
                            @Param("realName") String realName,
                            @Param("status") Integer status,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    // 统计读者总数
    int countReader(@Param("id") String id,
                    @Param("realName") String realName,
                    @Param("status") Integer status);

    // 新增读者
    void addReader(Reader reader);

    // 根据ID删除
    void deleteReaderById(@Param("id") String id);

    // 根据ID查询
    Reader selectById(@Param("id") String id);

    // 统计全部读者
    int countTotal();

    // 修改读者信息
    void updateReader(Reader reader);

    Reader login(@Param("readerId") String readerId, @Param("password") String password);

    int updatePwd(@Param("id") String id, @Param("newPwd") String newPwd);
    Reader selectByUsername(@Param("username") String username);
    int countBorrowByReaderId(@Param("readerId") String readerId);
    // 根据身份证号查询读者（校验身份证是否重复）
    Reader selectByIdCard(@Param("id") String id);
}