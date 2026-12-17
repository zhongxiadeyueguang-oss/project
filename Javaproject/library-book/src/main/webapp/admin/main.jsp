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
    <title>首页</title>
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
        .bg-orange { background: #f0ad4e; }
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
            font-size:30px;
            color:#333;
        }
    </style>
</head>
<body>
<div class="top-bar">
    <div><i class="fa fa-book mr-2"></i>图书借阅系统 - 管理员端</div>
    <div><a href="${pageContext.request.contextPath}/admin/logout" style="color:#fff;text-decoration:none;">退出</a></div>
</div>

<div class="sidebar">
    <div class="logo"><i class="fa fa-user-circle mr-2"></i>管理员菜单</div>
    <a href="${pageContext.request.contextPath}/admin/main" class="active"><i class="fa fa-home mr-2"></i>首页</a>

    <a href="javascript:;" onclick="toggle('menu1')"><i class="fa fa-cog mr-2"></i>系统管理 <i class="fa fa-angle-down pull-right"></i></a>
    <div class="submenu" id="menu1">
        <a href="${pageContext.request.contextPath}/book/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>书籍管理</a>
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
    <h4>系统首页</h4>

    <c:if test="${admin != null}">
        <div class="login-info">
                ${admin.id} &nbsp;&nbsp; ${admin.username}，欢迎你
        </div>
    </c:if>

    <div class="row mt-3 mb-4">
        <div class="col-md-3">
            <div class="stat-card bg-blue1">
                <div class="num">${readerCount}</div>
                <div>读者总数</div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="stat-card bg-orange">
                <div class="num">${borrowingCount}</div>
                <div>借阅中</div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="stat-card bg-red">
                <div class="num">${overdueCount}</div>
                <div>到期待还</div>
            </div>
        </div>
    </div>

</div>

<script>
    function toggle(id){
        let obj = document.getElementById(id);
        obj.style.display = obj.style.display === "block" ? "none" : "block";
    }
</script>
</body>
</html>