<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>图书管理系统</title>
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
        }
        .box{width:600px;background:#fff;border-radius:20px;overflow:hidden;box-shadow:0 10px 40px rgba(0,0,0.15);}
        .left{width:50%;float:left;background:#f5f9ff;height:400px;display:flex;align-items:center;justify-content:center;flex-direction:column;}
        .right{width:50%;float:left;padding:50px 35px;height:400px;background:linear-gradient(135deg,#f8faff 0%,#eef4ff 100%);}
        .title{font-size:22px;font-weight:bold;margin-bottom:10px;}
        .sub{color:#888;font-size:13px;margin-bottom:30px;}
        .btn{width:100%;height:48px;border-radius:8px;margin-bottom:15px;font-weight:bold;font-size:15px;display:flex;align-items:center;justify-content:center;color: black;text-underline: none}
        a.btn:link,
        a.btn:visited,
        a.btn:hover,
        a.btn:active{
            text-decoration: none !important;
            color: inherit !important;
            outline: none !important;
        }
    </style>
</head>
<body>
<div class="box">
    <div class="left">
        <i class="fa fa-book" style="font-size:80px;color:#007bff;opacity:0.2;"></i>
        <div style="font-size:18px;font-weight:bold;color:#007bff;margin-top:20px;">图书管理系统</div>
    </div>
    <div class="right">
        <div class="title">欢迎使用</div>
        <div class="sub">Library Management System</div>
        <a href="admin/toLogin" class="btn btn-primary">
            <i class="fa fa-user-secret mr-2"></i>管理员登录
        </a>
        <a href="reader/toLogin" class="btn btn-success">
            <i class="fa fa-users mr-2"></i>读者登录
        </a>
    </div>
</div>
<script src="static/js/jquery.min.js"></script>
<script src="static/js/bootstrap.min.js"></script>
</body>
</html>