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
    <title>办理还书</title>
    <link rel="stylesheet" href="static/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <style>
        *{margin:0;padding:0;box-sizing:border-box;font-family:"Microsoft Yahei",sans-serif;}
        body{background:#f5f7fa;}
        .top-bar{height:55px;background:#007bff;color:#fff;line-height:55px;padding:0 20px;display:flex;justify-content:space-between;}
        .sidebar{width:200px;background:#222831;min-height:calc(100vh - 55px);float:left;color:#fff;}
        .sidebar .logo{
            padding:15px 20px;
            font-weight:bold;
            border-bottom: 1px solid #393E46; /* 这里是修正后的写法 */
        }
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

        .form-container {
            margin-top: 25px;
            width: 420px;
        }
        .form-item {
            display: flex;
            align-items: center;
            margin-bottom: 18px;
        }
        .form-item label {
            width: 85px;
            text-align: right;
            margin-right: 12px;
            font-size: 14px;
            color: #333;
        }
        .form-item input {
            flex: 1;
            height: 34px;
            padding: 0 10px;
            border: 1px solid #ccc;
            border-radius: 4px;
            font-size: 14px;
        }
        .btn-box {
            margin-top: 10px;
            margin-left: 97px;
        }
        .btn-box button {
            height: 34px;
            padding: 0 18px;
            font-size: 14px;
            border-radius: 4px;
            cursor: pointer;
            border: none;
            margin-right: 12px;
        }
        .btn-submit {
            background-color: #007bff;
            color: #fff;
        }
        .btn-back {
            background-color: #ffffff;
            color: #333;
            border: 1px solid #ccc !important;
        }

        .error-tip{
            position: fixed;
            top: 30px;
            left: 50%;
            transform: translateX(-50%);
            background: #dc3545;
            color: #fff;
            padding: 10px 20px;
            border-radius: 4px;
            font-size: 14px;
            z-index: 9999;
            display: none;
        }
    </style>
</head>
<body>
<div class="error-tip" id="errorTip">数据输入错误或数据不存在，请重新输入</div>

<div class="top-bar">
    <div><i class="fa fa-book mr-2"></i>图书管理系统</div>
    <div><a href="${pageContext.request.contextPath}/admin/logout" style="color:#fff">退出</a></div>
</div>

<div class="sidebar">
    <div class="logo"><i class="fa fa-user-circle mr-2"></i>管理员菜单</div>
    <a href="${pageContext.request.contextPath}/admin/main"><i class="fa fa-home mr-2"></i>首页</a>
    <a href="javascript:;" onclick="toggle('menu1')"><i class="fa fa-cog mr-2"></i>系统管理 <i class="fa fa-angle-down pull-right"></i></a>
    <div class="submenu" id="menu1">
        <a href="${pageContext.request.contextPath}/book/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>书籍管理</a>
        <a href="${pageContext.request.contextPath}/reader/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>读者管理</a>
    </div>

    <a href="javascript:;" onclick="toggle('menu2')"><i class="fa fa-exchange mr-2"></i>借阅管理 <i class="fa fa-angle-down pull-right"></i></a>
    <div class="submenu" id="menu2" style="display:block;">
        <a href="${pageContext.request.contextPath}/borrow/list" class="pl-4"><i class="fa fa-angle-right mr-1"></i>借阅记录</a>
        <a href="${pageContext.request.contextPath}/borrow/toAdd" class="pl-4"><i class="fa fa-angle-right mr-1"></i>办理借书</a>
        <a href="${pageContext.request.contextPath}/borrow/toReturn" class="pl-4 active"><i class="fa fa-angle-right mr-1"></i>办理还书</a>
    </div>

    <a href="${pageContext.request.contextPath}/admin/updatePwd"><i class="fa fa-key mr-2"></i>修改密码</a>
</div>

<div class="content">
    <h4>办理还书</h4>
    <div class="form-container">
        <!-- 表单提交前执行校验 -->
        <form action="${pageContext.request.contextPath}/borrow/doReturn" method="get" onsubmit="return checkForm()">
            <div class="form-item">
                <label>借阅记录ID</label>
                <input type="text" id="borrowId" name="id" placeholder="请输入纯数字ID">
            </div>
            <!-- 重点：移除 name 属性，不再提交这两个输入框的值 -->
            <div class="form-item">
                <label>读者 ID</label>
                <input type="text" placeholder="">
            </div>
            <div class="form-item">
                <label>书籍 ISBN</label>
                <input type="text" placeholder="">
            </div>

            <div class="btn-box">
                <button type="submit" class="btn-submit">确认还书</button>
                <button type="button" class="btn-back" onclick="location.href='${pageContext.request.contextPath}/borrow/list'">返回</button>
            </div>
        </form>
    </div>
</div>

<script>
    function toggle(id){
        let obj = document.getElementById(id);
        obj.style.display = obj.style.display === "block" ? "none" : "block";
    }

    // 显示错误悬浮窗
    function showError(){
        let tip = document.getElementById("errorTip");
        tip.style.display = "block";
        setTimeout(function(){
            tip.style.display = "none";
        },3000);
    }

    // 前端强校验：非空、只能输入数字
    function checkForm(){
        let inputVal = document.getElementById("borrowId").value.trim();
        // 空值 / 包含非数字字符 → 弹窗 + 阻止提交
        if(inputVal === "" || !/^[0-9]+$/.test(inputVal)){
            showError();
            return false;
        }
        return true;
    }

    <%-- 读取控制器Model中的error标志，页面加载自动弹窗 --%>
    <c:if test="${error}">
    window.onload = function(){
        showError();
    }
    </c:if>
</script>
</body>
</html>