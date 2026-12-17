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
        .submenu{background:#2a3038;display:none;}
        .pl-4{padding-left: 40px !important;}
        .pull-right {
            float: right !important;
        }
        .mr-1{margin-right: 4px !important;}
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
        .btn-edit{
            background:#17a2b8;color:#fff;
            padding:3px 6px; border-radius:3px;
            font-size:12px; text-decoration:none;
        }
        .btn-delete{
            background:#dc3545;color:#fff;
            padding:3px 6px; border-radius:3px;
            font-size:12px; text-decoration:none;
        }
        .page-wrap{
            width:100%;
            margin-top:1px;
            padding-top:8px;
            text-align:center;
            font-size:13px;
        }
    </style>
</head>
<body>
<div class="top-bar">
    <div><i class="fa fa-book mr-2"></i>图书管理系统</div>
    <div><a href="${pageContext.request.contextPath}/admin/logout" style="color:#fff">退出</a></div>
</div>

<div class="sidebar">
    <div class="logo"><i class="fa fa-user-circle mr-2"></i>管理员菜单</div>
    <a href="${pageContext.request.contextPath}/admin/main"><i class="fa fa-home mr-2"></i>首页</a>

    <a href="javascript:;" onclick="toggle('menu1')"><i class="fa fa-cog mr-2"></i>系统管理 <i class="fa fa-angle-down pull-right"></i></a>
    <div class="submenu" id="menu1" style="display:block;">
        <a href="${pageContext.request.contextPath}/book/list" class="pl-4 active"><i class="fa fa-angle-right mr-1"></i>书籍管理</a>
        <a href="${pageContext.request.contextPath}/reader/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>读者管理</a>
    </div>

    <a href="javascript:;" onclick="toggle('menu2')"><i class="fa fa-exchange mr-2"></i>借阅管理 <i class="fa fa-angle-down pull-right"></i></a>
    <div class="submenu" id="menu2">
        <a href="${pageContext.request.contextPath}/borrow/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>借阅记录</a>
        <a href="${pageContext.request.contextPath}/borrow/toAdd" class="pl-4"><i class="fa fa-angle-right mr-1"></i>办理借书</a>
        <a href="${pageContext.request.contextPath}/borrow/toReturn" class="pl-4"><i class="fa fa-angle-right mr-1"></i>办理还书</a>
    </div>

    <a href="${pageContext.request.contextPath}/admin/updatePwd"><i class="fa fa-key mr-2"></i>修改密码</a>
</div>

<div class="content">
    <h4>全部图书</h4>

    <form action="${pageContext.request.contextPath}/book/list" method="get" style="margin:5px 0; display:flex;gap:5px;">
        <input type="text" name="bookName" value="${bookName}" placeholder="书名"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="author" value="${author}" placeholder="作者"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="publisher" value="${publisher}" placeholder="出版社"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="bookType" value="${bookType}" placeholder="图书分类"
               class="form-control form-control-sm" style="padding:5px;">
        <input type="text" name="isbn" value="${isbn}" placeholder="ISBN"
               class="form-control form-control-sm" style="padding:5px;">
        <button type="submit" style="padding:5px 12px; background-color: #00bcd4; color:#fff; border:none; border-radius:3px;">
            查询
        </button>
        <a href="${pageContext.request.contextPath}/book/toAdd" style="padding:5px 12px; background-color: #00bcd4; color:#fff; text-decoration:none; border-radius:3px;">
            添加
        </a>
    </form>

    <table class="table">
        <col width="20%">
        <col width="20%">
        <col width="20%">
        <col width="10%">
        <col width="10%">
        <col width="5%">
        <col width="5%">
        <col width="5%">
        <col width="5%">
        <tr>
            <th>书名</th>
            <th>作者</th>
            <th>出版社</th>
            <th>ISBN</th>
            <th>图书分类</th>
            <th>库存</th>
            <th>剩余本数</th>
            <th>编辑</th>
            <th>删除</th>
        </tr>
        <c:forEach items="${bookList}" var="book">
            <tr>
                <td>${book.bookName}</td>
                <td>${book.author}</td>
                <td>${book.publisher}</td>
                <td>${book.isbn}</td>
                <td>${book.bookType}</td>
                <td>${book.stock}</td>
                <td style="color:blue;font-weight:bold">${book.remainStock}</td>
                <td><a href="${pageContext.request.contextPath}/book/bookEdit?id=${book.id}" class="btn-edit">编辑</a></td>
                <td><a href="${pageContext.request.contextPath}/book/delete?id=${book.id}&pageNum=${pageNum}&bookName=${bookName}&author=${author}&publisher=${publisher}&bookType=${bookType}&isbn=${isbn}" class="btn-delete" onclick="return confirm('确定删除？')">删除</a></td>
            </tr>
        </c:forEach>
    </table>

    <div class="page-wrap">
        <form action="${pageContext.request.contextPath}/book/list" method="get" style="display:inline;">
            <input type="hidden" name="pageNum" value="${pageNum-1}">
            <input type="hidden" name="bookName" value="${bookName}">
            <input type="hidden" name="author" value="${author}">
            <input type="hidden" name="publisher" value="${publisher}">
            <input type="hidden" name="bookType" value="${bookType}">
            <input type="hidden" name="isbn" value="${isbn}">
            <button type="submit" style="background:#fff; padding:5px; border:1px solid #ccc;" <c:if test="${pageNum <= 1}">disabled</c:if>>
                上一页
            </button>
        </form>

        <span style="margin:0 10px;">第 ${pageNum} 页 / 共 ${totalPage} 页</span>

        <form action="${pageContext.request.contextPath}/book/list" method="get" style="display:inline;">
            <input type="hidden" name="pageNum" value="${pageNum+1}">
            <input type="hidden" name="bookName" value="${bookName}">
            <input type="hidden" name="author" value="${author}">
            <input type="hidden" name="publisher" value="${publisher}">
            <input type="hidden" name="bookType" value="${bookType}">
            <input type="hidden" name="isbn" value="${isbn}">
            <button type="submit" style="background:#fff; padding:5px; border:1px solid #ccc;" <c:if test="${pageNum >= totalPage}">disabled</c:if>>
                下一页
            </button>
        </form>
    </div>
</div>

<script>
    function toggle(id){
        let obj=document.getElementById(id);
        obj.style.display=obj.style.display==="block"?"none":"block";
    }
</script>
<c:if test="${not empty msg}">
    <script>
        alert("${msg}");
    </script>
</c:if>

<script>
    function toggle(id){
        let obj=document.getElementById(id);
        obj.style.display=obj.style.display==="block"?"none":"block";
    }
</script>
</body>
</html>