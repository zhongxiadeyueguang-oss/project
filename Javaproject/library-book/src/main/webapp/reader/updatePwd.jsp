<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>修改密码</title>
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
        .msg{color:red;margin:10px 0 10px 110px;}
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
    <a href="${pageContext.request.contextPath}/reader/myInfo"><i class="fa fa-user-circle mr-2 pull-right"></i>个人信息</a>
    <a href="${pageContext.request.contextPath}/reader/bookList"><i class="fa fa-book mr-2 pull-right"></i>图书查询</a>
    <a href="${pageContext.request.contextPath}/reader/myBorrow"><i class="fa fa-list-alt mr-2 pull-right"></i>我的借阅</a>
    <a href="${pageContext.request.contextPath}/reader/updatePwd" class="active"><i class="fa fa-key mr-2 pull-right"></i>修改密码</a>
</div>

<div class="content">
    <h4>修改密码</h4>
    <c:if test="${msg != null}">
    <div class="msg">${msg}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/reader/updatePwd" method="post">
        <div class="form-item">
            <label>原密码：</label>
            <input type="password" name="oldPwd" required placeholder="请输入原密码">
        </div>
        <div class="form-item">
            <label>新密码：</label>
            <input type="password" name="newPwd" required placeholder="密码长度不少于6位，并且包含数字与字母">
        </div>
        <div class="form-item">
            <label>确认新密码：</label>
            <input type="password" name="rePwd" required placeholder="请再次输入新密码">
        </div>
        <div class="btn-group">
            <button type="submit" class="btn-save">提交修改</button>
        </div>
    </form>
</body>
</html>