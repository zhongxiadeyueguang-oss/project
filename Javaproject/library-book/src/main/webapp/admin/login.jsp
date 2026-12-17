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
    <title>系统登录</title>
    <link rel="stylesheet" href="static/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <style>
        *{margin:0;padding:0;box-sizing:border-box;font-family:"Microsoft Yahei",sans-serif;}
        body{
            background: linear-gradient(135deg, #007bff 0%, #20c997 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
        }
        .back-home{
            position: absolute;
            top: 25px;
            right: 30px;
            color: #fff;
            font-size: 15px;
            text-decoration: none;
            padding: 6px 12px;
            border: 1px solid #fff;
            border-radius: 6px;
        }
        .back-home:hover{
            background: rgba(255,255,255,0.2);
        }
        .login-wrap{
            width: 720px;
            background: #fff;
            border-radius: 20px;
            overflow: hidden;
            display: flex;
            box-shadow: 0 15px 50px rgba(0,0,0.1);
        }
        .login-left{
            width:50%;
            background:#f0f7ff;
            display:flex;
            align-items:center;
            justify-content:center;
        }
        .login-right{
            width:50%;
            padding:60px 40px;
        }
        .form-item{margin-bottom:22px;position:relative;}
        .form-item i{position: absolute;left: 12px;top: 38px;color: #aaa;}
        .form-control{
            width: 100% !important;
            height: 46px;
            border-radius: 8px;
            border: 1px solid #e0e7ff;
            padding-left: 38px;
        }
        .btn-login{
            width:100%;
            height:46px;
            border-radius:8px;
            background: linear-gradient(90deg,#007bff 0%,#0099ff 100%);
            border:none;
            font-weight:600;
            color:#fff;
        }
        .error-toast {
            position: fixed;
            bottom: 30px;
            left: 50%;
            transform: translateX(-50%);
            background-color: #991b1b;
            color: white;
            padding: 16px 24px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            gap: 12px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.2);
            z-index: 9999;
            min-width: 320px;
        }
        .error-toast .icon-cross {
            width: 24px;
            height: 24px;
            border: 2px solid white;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 16px;
        }
        .error-toast .close-btn {
            margin-left: auto;
            font-size: 24px;
            cursor: pointer;
            opacity: 0.8;
        }
    </style>
</head>
<body>
<a href="index.jsp" class="back-home">
    <i class="fa fa-home mr-1"></i>返回首页
</a>

<div class="login-wrap">
    <div class="login-left">
        <i class="fa fa-id-card" style="font-size:100px;color:#007bff;opacity:0.15;"></i>
    </div>
    <div class="login-right">
        <div style="font-size:13px;color:#999">User Login</div>
        <h3 style="margin:6px 0 25px">欢迎登录后台系统</h3>

        <form action="${pageContext.request.contextPath}/admin/login" method="post">
            <div class="form-item">
                <label style="font-size:14px;display:block">账号</label>
                <i class="fa fa-user"></i>
                <input type="text" name="username" class="form-control" placeholder="请输入账号" required>
            </div>
            <div class="form-item">
                <label style="font-size:14px;display:block">密码</label>
                <i class="fa fa-lock"></i>
                <input type="password" name="password" class="form-control" placeholder="请输入密码" required>
            </div>
            <button type="submit" class="btn-login">登 录</button>
        </form>
    </div>
</div>

<c:if test="${msg != null}">
    <div class="error-toast" id="errorToast">
        <span class="icon-cross">×</span>
        <span>${msg}</span>
        <span class="close-btn" onclick="document.getElementById('errorToast').style.display='none'">×</span>
    </div>
</c:if>

<script src="static/js/jquery.min.js"></script>
<script src="static/js/bootstrap.min.js"></script>
</body>
</html>