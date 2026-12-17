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
    <title>我的借阅记录</title>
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
        .status-1{color:red;}
        .status-0{color:green;}
        a{text-decoration: none;color:#a4b0be;}
        /* 分页样式：居中固定、不换行、位置不变 */
        .page-wrap{margin-top:15px;text-align:center;white-space:nowrap;}
        .page-wrap form{display:inline-block;margin:0 5px;}
        .page-wrap button{padding:5px 12px;background:#fff;border:1px solid #ccc;border-radius:3px;}
        .page-wrap span{margin:0 10px;font-size:14px;}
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
    <a href="${pageContext.request.contextPath}/reader/myBorrow" class="active"><i class="fa fa-list-alt mr-2 pull-right"></i>我的借阅</a>
    <a href="${pageContext.request.contextPath}/reader/updatePwd"><i class="fa fa-key mr-2 pull-right"></i>修改密码</a>
</div>

<div class="content">
    <h4>我的借阅记录</h4>
    <table class="table">
        <tr>
            <th>借阅ID</th>
            <th>图书名称</th>
            <th>借阅时间</th>
            <th>应还时间</th>
            <th>实际归还时间</th>
            <th>逾期费用</th>
            <th>状态</th>
        </tr>
        <c:forEach items="${borrowList}" var="br">
            <tr>
                <td>${br.id}</td>
                <td>${br.bookName}</td>
                <td><fmt:formatDate value="${br.borrowTime}" pattern="yyyy/MM/dd"/></td>
                <td><fmt:formatDate value="${br.returnTime}" pattern="yyyy/MM/dd"/></td>
                <td>
                    <c:choose>
                        <c:when test="${empty br.actualReturnTime}">未归还</c:when>
                        <c:otherwise><fmt:formatDate value="${br.actualReturnTime}" pattern="yyyy/MM/dd"/></c:otherwise>
                    </c:choose>
                </td>
                <td>${br.overdueFee}</td>
                <td class="${br.brStatus == 1 ? 'status-1' : 'status-0'}">
                    <c:if test="${br.brStatus == 1}">借阅中</c:if>
                    <c:if test="${br.brStatus == 0}">已归还</c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty borrowList}">
            <tr>
                <td colspan="7">暂无借阅记录</td>
            </tr>
        </c:if>
    </table>

    <!-- 分页区域：移除disabled，按钮永久可点击 -->
    <div class="page-wrap">
        <form action="${pageContext.request.contextPath}/reader/myBorrow" method="get">
            <input type="hidden" name="pageNum" value="${pageNum - 1}">
            <input type="hidden" name="pageSize" value="${pageSize}">
            <button type="submit">上一页</button>
        </form>
        <span>第 ${pageNum} 页 / 共 ${totalPage} 页</span>
        <form action="${pageContext.request.contextPath}/reader/myBorrow" method="get">
            <input type="hidden" name="pageNum" value="${pageNum + 1}">
            <input type="hidden" name="pageSize" value="${pageSize}">
            <button type="submit">下一页</button>
        </form>
    </div>
</div>
</body>
</html>