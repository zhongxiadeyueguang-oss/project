package com.jxiot.controller;

import com.jxiot.entity.Goods;
import com.jxiot.entity.Type;
import com.jxiot.mapper.GoodsMapper;
import com.jxiot.mapper.TypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/hate")
public class IndexController {
    @Autowired
    TypeMapper typeMapper;
    @Autowired
    GoodsMapper goodsMapper;
    // 跳转修改页面
    @GetMapping("/love")
    private String init(String id, Model model, HttpSession session, HttpServletRequest request) {
        List<Type> typeList = typeMapper.getAllType();
        // 滚动商品
        List<Map<String,Object>> ScrollGood=goodsMapper.getScrollGood();
        request.setAttribute("scroll",ScrollGood);
        List<Map<String,Object>> hotList=goodsMapper.getHotGoods(2);
        request.setAttribute("scroll",ScrollGood);
        List<Map<String,Object>> newList=goodsMapper.getNewGoods(3);
        request.setAttribute("hotList",hotList);
        session.setAttribute("newList", newList);
        return "index";
    }
    @GetMapping("goods_list")
    private String goodsList(Model model, HttpServletRequest request) {
        int id=0;
        if(request.getParameter("typeid")!=null)
        {
            id=Integer.parseInt(request.getParameter("typeid"));
        }
        List<Goods> goodsList = goodsMapper.getGoodsByTypeID(id);
        request.setAttribute("goodsList",goodsList);
        request.setAttribute("typename",request.getParameter("typename"));
        return "goods_list";
    }
    @GetMapping("goods_detail")
    private String goodsDetail(int id, Model model, HttpServletRequest request) {
        Goods goods = goodsMapper.getGoodsByID(id);
        model.addAttribute("g",goods);
        List<Type> typeList = typeMapper.getAllType();
        request.setAttribute("typeList", typeList);
        return "goods_detail";
    }
}
