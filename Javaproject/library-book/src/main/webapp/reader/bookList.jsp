<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>图书列表</title>
    <link rel="stylesheet" href="static/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <style>
        *{margin:0;padding:0;box-sizing:border-box;font-family:"Microsoft Yahei",sans-serif;}
        body{background:#f5f7fa;}
        .top-bar{height:55px;background:#007bff;color:#fff;line-height:55px;padding:0 20px;display:flex;justify-content:space-between;}
        .sidebar{width:200px;background:#222831;min-height:calc(100vh - 55px);float:left;color:#fff;}
        .sidebar .logo{padding:15px 20px;font-weight:bold;border-bottom:1px solid #393E46;}
        .sidebar a{display:block;padding:13px 20px;color:#a4b0be;text-decoration:none;font-size:14px;}
        .sidebar a.active{background:#007bff;color:#fff;}
        .pull-right {
            float: right !important;
        }
        .mr-2{margin-right: 8px !important;}
        .content{margin-left:200px;padding:10px 15px 15px 15px;}

        .table{
            width:100% !important;
            border-collapse: collapse;
            font-size:13px;
            table-layout: fixed;
            margin-top: 10px;
            margin-bottom: 0 !important;
        }
        .table th,.table td{
            border:1px solid #ccc;
            padding:4px 6px;
            text-align:center;
        }
        .page-wrap{
            width:100%;
            margin-top:1px;
            padding-top:8px;
            text-align:center;
            font-size:13px;
        }
        a{text-decoration: none;}
    </style>
</head>
<body>
<div class="top-bar">
    <div><i class="fa fa-book mr-2"></i>图书管理系统 - 读者端</div>
    <div><a href="${pageContext.request.contextPath}/reader/logout" style="color:#fff">退出</a></div>
</div>

<div class="sidebar">
    <div class="logo"><i class="fa fa-user mr-2"></i>读者功能菜单</div>
    <a href="${pageContext.request.contextPath}/reader/main"><i class="fa fa-home mr-2 pull-right"></i>首页</a>
    <a href="${pageContext.request.contextPath}/reader/myInfo"><i class="fa fa-user-circle mr-2 pull-right"></i>个人信息</a>
    <a href="${pageContext.request.contextPath}/reader/bookList" class="active"><i class="fa fa-book mr-2 pull-right"></i>图书查询</a>
    <a href="${pageContext.request.contextPath}/reader/myBorrow"><i class="fa fa-list-alt mr-2 pull-right"></i>我的借阅</a>
    <a href="${pageContext.request.contextPath}/reader/updatePwd"><i class="fa fa-key mr-2 pull-right"></i>修改密码</a>
</div>

<div class="content">
    <h4>全部图书</h4>

    <!-- 查询表单 -->
    <form action="${pageContext.request.contextPath}/reader/bookList" method="get" style="margin:5px 0; display:flex;gap:5px;">
        <input type="text" name="bookName" value="${bookName}" placeholder="书名"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="author" value="${author}" placeholder="作者"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="publisher" value="${publisher}" placeholder="出版社"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="bookType" value="${bookType}" placeholder="图书分类"
               class="form-control form-control-sm" style="padding:5px;">
        <button type="submit" style="padding:5px 12px; background-color: #00bcd4; color:#fff; border:none; border-radius:3px;">
            查询
        </button>
    </form>

    <!-- 数据表格 -->
    <table class="table">
        <col width="22%">
        <col width="22%">
        <col width="22%">
        <col width="12%">
        <col width="12%">
        <col width="10%">
        <tr>
            <th>书名</th>
            <th>作者</th>
            <th>出版社</th>
            <th>ISBN</th>
            <th>图书分类</th>
            <th>剩余本数</th>
        </tr>
        <c:forEach items="${bookList}" var="book">
            <tr>
                <td>${book.bookName}</td>
                <td>${book.author}</td>
                <td>${book.publisher}</td>
                <td>${book.isbn}</td>
                <td>${book.bookType}</td>
                <td style="color:blue;font-weight:bold">${book.remainStock}</td>
            </tr>
        </c:forEach>
    </table>

    <!-- 统一标准分页区域 -->
    <div class="page-wrap">
        <form action="${pageContext.request.contextPath}/reader/bookList" method="get" style="display:inline;">
            <input type="hidden" name="pageNum" value="${pageNum - 1}">
            <input type="hidden" name="pageSize" value="${pageSize}">
            <input type="hidden" name="bookName" value="${bookName}">
            <input type="hidden" name="author" value="${author}">
            <input type="hidden" name="publisher" value="${publisher}">
            <input type="hidden" name="bookType" value="${bookType}">
            <button type="submit" style="background:#fff; padding:5px; border:1px solid #ccc;" <c:if test="${pageNum <= 1}">disabled</c:if>>上一页</button>
        </form>

        <span style="margin:0 10px;">第 ${pageNum} 页 / 共 ${totalPage} 页</span>

        <form action="${pageContext.request.contextPath}/reader/bookList" method="get" style="display:inline;">
            <input type="hidden" name="pageNum" value="${pageNum + 1}">
            <input type="hidden" name="pageSize" value="${pageSize}">
            <input type="hidden" name="bookName" value="${bookName}">
            <input type="hidden" name="author" value="${author}">
            <input type="hidden" name="publisher" value="${publisher}">
            <input type="hidden" name="bookType" value="${bookType}">
            <button type="submit" style="background:#fff; padding:5px; border:1px solid #ccc;" <c:if test="${pageNum >= totalPage}">disabled</c:if>>下一页</button>
        </form>
    </div>
</div>

<script>
    function toggle(id){
        let obj=document.getElementById(id);
        obj.style.display = obj.style.display === "block" ? "none" : "block";
    }
</script>
</body>
</html>