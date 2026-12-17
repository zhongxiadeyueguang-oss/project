<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>个人信息</title>
    <!-- 修复：使用完整上下文路径引用静态资源 -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/bootstrap.min.css">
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
        .content{margin-left:200px;padding:25px;}
        .form-item {
            margin: 15px 0;
            display: flex;
            align-items: center;
        }
        .form-item label {
            width: 100px;
            text-align: right;
            margin-right: 10px;
            font-size: 14px;
        }
        .form-item input {
            width: 300px;
            padding: 6px 8px;
            border: 1px solid #ccc;
            border-radius: 3px;
        }
        .btn-group {
            margin-left: 110px;
            margin-top: 20px;
        }
        .btn-save {
            background: #007bff;
            color: #fff;
            border: none;
            padding: 6px 18px;
            border-radius: 3px;
            cursor: pointer;
        }
        a{text-decoration: none;color:#a4b0be;}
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
    <a href="${pageContext.request.contextPath}/reader/myInfo" class="active"><i class="fa fa-user-circle mr-2 pull-right"></i>个人信息</a>
    <a href="${pageContext.request.contextPath}/reader/bookList"><i class="fa fa-book mr-2 pull-right"></i>图书查询</a>
    <a href="${pageContext.request.contextPath}/reader/myBorrow"><i class="fa fa-list-alt mr-2 pull-right"></i>我的借阅</a>
    <a href="${pageContext.request.contextPath}/reader/updatePwd"><i class="fa fa-key mr-2 pull-right"></i>修改密码</a>
</div>

<div class="content">
    <h4>个人信息</h4>
    <!-- 消息提示：成功绿色 / 错误红色 -->
    <c:if test="${not empty msg}">
        <div style="margin:10px 0; color: ${msg.contains('成功') ? 'green' : 'red'}">
                ${msg}
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/reader/updateInfo" method="post">
        <div class="form-item">
            <label>读者ID：</label>
            <input type="text" value="${reader.id}" disabled>
        </div>
        <div class="form-item">
            <label>用户名：</label>
            <input type="text" name="username" value="${reader.username}" required>
        </div>
        <div class="form-item">
            <label>真实姓名：</label>
            <input type="text" name="realName" value="${reader.realName}" disabled>
        </div>
        <div class="form-item">
            <label>联系电话：</label>
            <input type="text" name="phone" value="${reader.phone}">
        </div>
        <div class="form-item">
            <label>注册时间：</label>
            <input type="text" disabled
                   value="<fmt:formatDate value='${reader.regTime}' pattern='yyyy/MM/dd'/>">
        </div>
        <div class="btn-group">
            <button type="submit" class="btn-save">保存修改</button>
        </div>
    </form>
</div>
</body>
</html>