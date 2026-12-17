package com.jxiot.mapper;

import com.jxiot.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GoodsMapper {
    @Select("select g.id,g.name,g.cover,g.price  from recommend r,goods g where r.goods_id=g.id")
    List<Map<String,Object>> getScrollGood();
    @Select("<script>" +
            "select * from goods WHERE 1=1"+
            "<if test='typeID != 0'> AND type_id=#{typeID}</if>"+
            "</script>")
    public List<Goods> getGoodsByTypeID(@Param("typeID") int typeID);
    @Select("select * from goods where id=#{id}")
    Goods getGoodsByID(int id);
    @Select("select g.id,g.name,g.cover,g.price,t.name typename from recommend r,goods g,type t where type=#{recommendType} and r.goods_id=g.id and g.type_id=t.id")
    List<Map<String,Object>> getHotGoods(@Param("recommendType")Integer recommendType);
    @Select("select g.id,g.name,g.cover,g.price,t.name typename from recommend r,goods g,type t where type=#{recommendType} and r.goods_id=g.id and g.type_id=t.id")
    List<Map<String,Object>> getNewGoods(@Param("recommendType")Integer recommendType);
}
