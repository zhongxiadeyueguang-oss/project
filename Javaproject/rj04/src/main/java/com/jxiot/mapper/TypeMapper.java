package com.jxiot.mapper;

import com.jxiot.entity.Type;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TypeMapper {
    @Select("select * from type")
    List<Type> getAllType();

}
