<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>新增读者</title>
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

        .form-wrapper {
            background: #fff;
            border-radius: 4px;
            width: 400px;
            padding: 20px 30px 25px 30px;
        }
        .form-group {
            display: flex;
            align-items: center;
            margin-bottom: 15px;
        }
        .form-group label {
            width: 80px;
            text-align: right;
            margin-right: 10px;
            font-size: 14px;
        }
        .form-group input {
            flex: 1;
            padding: 6px 8px;
            border: 1px solid #ccc;
            border-radius: 3px;
            font-size: 14px;
        }
        .btn-group {
            display: flex;
            justify-content: flex-start;
            margin-top: 10px;
            margin-left: 90px;
            gap: 10px;
        }
        .btn-save {
            background: #007bff;
            border: none;
            color: #fff;
            padding: 6px 16px;
            border-radius: 3px;
            font-size: 14px;
            cursor: pointer;
        }
        .btn-back {
            background: #fff;
            border: 1px solid #ccc;
            color: #333;
            padding: 6px 16px;
            border-radius: 3px;
            font-size: 14px;
            cursor: pointer;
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
        <a href="${pageContext.request.contextPath}/book/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>书籍管理</a>
        <a href="${pageContext.request.contextPath}/reader/list" class="pl-4 active"><i class="fa fa-angle-right mr-1"></i>读者管理</a>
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
    <h4>新增读者</h4>
    <div class="form-wrapper">
        <form action="${pageContext.request.contextPath}/reader/add" method="post">
            <!-- 新增：身份证号 -->
            <div class="form-group">
                <label>身份证号</label>
                <input name="id" value="${reader.id}" required>
            </div>
            <div class="form-group">
                <label>账号</label>
                <input name="username" value="${reader.username}" required>
            </div>
            <div class="form-group">
                <label>密码</label>
                <input name="password" value="${reader.password}" required>
            </div>
            <div class="form-group">
                <label>姓名</label>
                <input name="realName" value="${reader.realName}">
            </div>
            <div class="form-group">
                <label>电话</label>
                <input name="phone" value="${reader.phone}">
            </div>

            <div class="btn-group">
                <button type="submit" class="btn-save">保存</button>
                <button type="button" class="btn-back" onclick="window.location.href='${pageContext.request.contextPath}/reader/list'">返回</button>
            </div>
        </form>
    </div>
</div>

<script>
    function toggle(id){
        let obj=document.getElementById(id);
        obj.style.display=obj.style.display==="block"?"none":"block";
    }
</script>
<!-- 身份证重复提示弹窗 -->
<c:if test="${not empty msg}">
    <script>
        alert("${msg}");
    </script>
</c:if>
</body>
</html>