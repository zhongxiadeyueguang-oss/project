package com.dao;

import com.pojo.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserDao {
    List<User> selectAll();
    User selectById(Integer id);
    List<User> selectLikeName(String name);
    List<User> selectCondition(@Param("name") String name, @Param("address") String address);
    int insert(User user);
    int deleteById(Integer id);
    int update(User user);
}