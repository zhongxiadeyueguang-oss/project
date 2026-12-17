<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.dao.UserDao" %>
<%@ page import="com.pojo.User" %>
<%@ page import="org.springframework.context.ApplicationContext" %>
<%@ page import="org.springframework.context.support.ClassPathXmlApplicationContext" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>用户管理</title>
    <style>
        table{border-collapse: collapse;margin:20px auto;}
        td,th{border:1px solid #333;padding:6px 12px;}
        div{width:700px;margin:10px auto;}
    </style>
</head>
<body>
<h2 align="center">Spring+MyBatis 用户管理</h2>

<div>
    <h3>添加用户</h3>
    <form method="post">
        姓名：<input name="name">
        年龄：<input name="age">
        地址：<input name="address">
        <button name="opt" value="add">添加</button>
    </form>
</div>

<div>
    <h3>查询</h3>
    <form method="post">
        ID查询：<input name="uid">
        <button name="opt" value="findId">查询</button>
    </form>
    <br>
    <form method="post">
        模糊姓名：<input name="uname">
        <button name="opt" value="findName">模糊查询</button>
    </form>
    <br>
    <form method="post">
        组合查询：姓名<input name="cname"> 地址<input name="caddr">
        <button name="opt" value="findCondition">组合查询</button>
    </form>
</div>

<table>
    <tr>
        <th>ID</th><th>姓名</th><th>年龄</th><th>地址</th><th>操作</th>
    </tr>

    <%
        request.setCharacterEncoding("UTF-8");
        ApplicationContext ctx = new ClassPathXmlApplicationContext("applicationContext.xml");
        UserDao dao = ctx.getBean(UserDao.class);
        List<User> list = new ArrayList<>();
        String opt = request.getParameter("opt");

        if(opt == null) list = dao.selectAll();

        else if("add".equals(opt)){
            String name = request.getParameter("name");
            String ageStr = request.getParameter("age");
            String address = request.getParameter("address");
            User u = new User();
            u.setName(name);
            u.setAge(Integer.parseInt(ageStr));
            u.setAddress(address);
            dao.insert(u);
            list = dao.selectAll();
        }

        else if("del".equals(opt)){
            int id = Integer.parseInt(request.getParameter("id"));
            dao.deleteById(id);
            list = dao.selectAll();
        }

        else if("findId".equals(opt)){
            String idStr = request.getParameter("uid");
            if(idStr!=null && !idStr.isEmpty()){
                User u = dao.selectById(Integer.parseInt(idStr));
                if(u!=null) list.add(u);
            }
        }

        else if("findName".equals(opt)){
            String name = request.getParameter("uname");
            list = dao.selectLikeName(name);
        }

        else if("findCondition".equals(opt)){
            String name = request.getParameter("cname");
            String address = request.getParameter("caddr");
            list = dao.selectCondition(name,address);
        }

        for(User u : list){
    %>
    <tr>
        <td><%=u.getId()%></td>
        <td><%=u.getName()%></td>
        <td><%=u.getAge()%></td>
        <td><%=u.getAddress()%></td>
        <td><a href="?opt=del&id=<%=u.getId()%>">删除</a></td>
    </tr>
    <% } %>
</table>
</body>
</html>