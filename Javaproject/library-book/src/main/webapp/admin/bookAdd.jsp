<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String path = request.getContextPath();
    String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>
<html>
<head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <title>新增图书</title>
    <link rel="stylesheet" href="static/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <style>
        *{margin:0;padding:0;box-sizing:border-box;font-family:"Microsoft Yahei",sans-serif;}
        body{background:#f5f7fa;}
        /* 顶部栏、侧边栏样式完全统一 */
        .top-bar{height:55px;background:#007bff;color:#fff;line-height:55px;padding:0 20px;display:flex;justify-content:space-between;}
        .sidebar{width:200px;background:#222831;min-height:calc(100vh - 55px);float:left;color:#fff;}
        .sidebar .logo{padding:15px 20px;font-weight:bold;border-bottom:1px solid #393E46;}
        .sidebar a{display:block;padding:13px 20px;color:#a4b0be;text-decoration:none;font-size:14px;}
        .sidebar a.active{background:#007bff;color:#fff;}
        .submenu{background:#2a3038;display:none;}
        /* 图标/缩进样式统一 */
        .pl-4{padding-left: 40px !important;}
        .pull-right {float: right !important;}
        .mr-1{margin-right: 4px !important;}
        .mr-2{margin-right: 8px !important;}

        /* 原有表单样式、布局保持不变 */
        .content{margin-left:200px;padding:10px 15px 15px;}
        .form-item {
            display: flex;
            align-items: center;
            margin: 12px 0;
        }
        .form-item label {
            width: 80px;
            text-align: right;
            margin-right: 10px;
            font-size: 14px;
        }
        .form-item input {
            width: 280px;
            padding: 6px 8px;
            border: 1px solid #ccc;
            border-radius: 3px;
            font-size: 14px;
        }
        .btn-group {
            margin-top: 20px;
            padding-left: 90px;
        }
        .btn-save {
            background: #007bff;
            color: #fff;
            border: none;
            padding: 6px 18px;
            border-radius: 3px;
            font-size: 14px;
            cursor: pointer;
            margin-right: 10px;
        }
        .btn-back {
            background: #fff;
            color: #333;
            border: 1px solid #ccc;
            padding: 6px 18px;
            border-radius: 3px;
            font-size: 14px;
            text-decoration: none;
            display: inline-block;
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
        <!-- 书籍管理添加active高亮 -->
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
    <h4>新增图书</h4>

    <form action="${pageContext.request.contextPath}/book/add" method="post">
        <div class="form-item">
            <label>ISBN</label>
            <input name="isbn" required placeholder="请输入ISBN编号">
        </div>
        <div class="form-item">
            <label>书名</label>
            <input name="bookName" required placeholder="请输入图书名称">
        </div>
        <div class="form-item">
            <label>作者</label>
            <input name="author" placeholder="请输入作者">
        </div>
        <div class="form-item">
            <label>出版社</label>
            <input name="publisher" placeholder="请输入出版社">
        </div>
        <div class="form-item">
            <label>分类</label>
            <input name="bookType" placeholder="请输入图书分类">
        </div>
        <div class="form-item">
            <label>库存</label>
            <input name="stock" type="number" min="1" required placeholder="请输入库存数量">
        </div>

        <div class="btn-group">
            <button type="submit" class="btn-save">保存</button>
            <a href="${pageContext.request.contextPath}/book/list" class="btn-back">返回</a>
        </div>
    </form>
</div>

<script>
    function toggle(id){
        let obj=document.getElementById(id);
        obj.style.display=obj.style.display==="block"?"none":"block";
    }
    let errMsg = "${errorMsg}";
    if(errMsg && errMsg.trim() !== ""){
        alert(errMsg);
    }
</script>
</body>
</html>