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
    <title>读者首页</title>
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
        .stat-card {
            height: 110px;
            margin: 10px 0;
            border-radius: 6px;
            color: #fff;
            display: flex;
            flex-direction: column;
            justify-content: center;
            padding: 0 20px;
            font-size: 14px;
            width: 100%;
        }
        .stat-card .num {
            font-size: 36px;
            font-weight: bold;
            margin-bottom: 8px;
        }
        .bg-blue1 { background: #5bc0de; }
        .bg-red { background: #d9534f; }
        .row {
            width: 100%;
            margin: 0;
            padding: 0;
            display: flex;
            flex-wrap: wrap;
        }
        .col-md-3 {
            padding: 0 8px;
            flex: 0 0 33.3333%;
            max-width: 33.3333%;
        }
        .login-info{
            margin:10px 0 20px 0;
            font-size:18px;
            color:#333;
        }
        a{text-decoration: none;}
    </style>
</head>
<body>
<div class="top-bar">
    <div><i class="fa fa-book mr-2"></i>图书借阅系统 - 读者端</div>
    <div><a href="${pageContext.request.contextPath}/reader/logout" style="color:#fff">退出</a></div>
</div>

<div class="sidebar">
    <div class="logo"><i class="fa fa-user mr-2"></i>读者功能菜单</div>
    <a href="${pageContext.request.contextPath}/reader/main" class="active"><i class="fa fa-home mr-2 pull-right"></i>首页</a>
    <a href="${pageContext.request.contextPath}/reader/myInfo"><i class="fa fa-user-circle mr-2 pull-right"></i>个人信息</a>
    <a href="${pageContext.request.contextPath}/reader/bookList"><i class="fa fa-book mr-2 pull-right"></i>图书查询</a>
    <a href="${pageContext.request.contextPath}/reader/myBorrow"><i class="fa fa-list-alt mr-2 pull-right"></i>我的借阅</a>
    <a href="${pageContext.request.contextPath}/reader/updatePwd"><i class="fa fa-key mr-2 pull-right"></i>修改密码</a>
</div>

<div class="content">
    <h4>读者首页</h4>
    <div class="login-info">
        <c:if test="${reader != null}">
            您好！ID：${reader.id} &nbsp; 用户名：${reader.username} &nbsp; ${reader.realName}，欢迎使用图书借阅系统
        </c:if>
    </div>

    <div class="row mt-3 mb-4">
        <div class="col-md-3">
            <div class="stat-card bg-blue1">
                <div class="num">${borrowCount}</div>
                <div>当前在借图书</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="stat-card bg-red">
                <div class="num">${overdueCount}</div>
                <div>逾期未还图书</div>
            </div>
        </div>
    </div>
</div>

<script>
    function toggle(id){
        let obj = document.getElementById(id);
        obj.style.display = obj.style === "block" ? "none" : "block";
    }
</script>
</body>
</html>