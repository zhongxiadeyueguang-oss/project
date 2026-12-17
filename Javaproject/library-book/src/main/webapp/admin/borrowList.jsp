<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <base href="<%=request.getContextPath()%>/"/>
    <meta charset="UTF-8">
    <title>借阅记录</title>
    <link rel="stylesheet" href="static/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <style>
        *{margin:0;padding:0;box-sizing:border-box;font-family:"Microsoft Yahei",sans-serif;}
        body{background:#f5f7fa;}
        .top-bar{height:55px;background:#007bff;color:#fff;line-height:55px;padding:0 20px;display:flex;justify-content:space-between;}
        .sidebar{width:200px;background-color:#222831;min-height:calc(100vh - 55px);float:left;color:#fff;}
        .sidebar .logo{padding:15px 20px;font-weight:bold;border-bottom:1px solid #393E46;}
        .sidebar a{display:block;padding:13px 20px;color:#a4b0be;text-decoration:none;font-size:14px;}
        .sidebar a.active{background:#007bff;color:#fff;}
        .submenu{background-color:#2a3038;display:none;}
        .pl-4{padding-left: 40px !important;}
        .pull-right {
            float: right !important;
        }
        .mr-1{margin-right: 4px !important;}
        .mr-2{margin-right: 8px !important;}
        .content{margin-left:200px;padding:20px;}

        .search-bar {
            margin-bottom: 15px;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .search-bar input {
            height: 34px;
            padding: 0 10px;
            border: 1px solid #ccc;
            border-radius: 3px;
            font-size: 14px;
        }
        .search-bar select {
            height: 34px;
            padding: 0 10px;
            border: 1px solid #ccc;
            border-radius: 3px;
            font-size: 14px;
            background-color: #fff;
        }
        .btn-search {
            background-color: #17a2b8;
            color: #fff;
            border: none;
            padding: 6px 16px;
            border-radius: 3px;
            font-size: 14px;
            cursor: pointer;
        }
        .btn-action {
            background-color: #17a2b8;
            color: #fff;
            border: none;
            padding: 6px 16px;
            border-radius: 3px;
            font-size: 14px;
            cursor: pointer;
        }

        .table{
            width:100% !important;
            border-collapse: collapse;
            font-size:13px;
            background-color: #fff;
            table-layout: fixed;
            margin-top: 10px;
            margin-bottom: 0 !important;
        }
        .table th,.table td{
            border:1px solid #ddd;
            padding: 8px;
            text-align: center;
            font-size: 13px;
        }
        .table th {
            background-color: #f8f9fa;
            font-weight: bold;
        }

        .pagination {
            margin-top: 10px;
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 8px;
        }
        .pagination a {
            border: 1px solid #ccc;
            background-color: #fff;
            color: #333;
            padding: 4px 8px;
            border-radius: 3px;
            font-size: 14px;
            text-decoration: none;
        }
        .pagination a:hover {
            background-color: #f0f0f0;
        }
        /* 还书按钮样式 */
        .btn-return{
            background: #28a745;
            color:#fff;
            padding:4px 8px;
            text-decoration:none;
            border-radius:3px;
            margin-right:6px;
        }
        .btn-del{
            background: #dc3545;
            color:#fff;
            padding:4px 8px;
            text-decoration:none;
            border-radius:3px;
        }
    </style>
</head>
<body>
<div class="top-bar">
    <div><i class="fa fa-book mr-1"></i>图书管理系统</div>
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
        <a href="${pageContext.request.contextPath}/borrow/list" class="pl-4 active"><i class="fa fa-angle-right mr-1"></i>借阅记录</a>
        <a href="${pageContext.request.contextPath}/borrow/toAdd" class="pl-4"><i class="fa fa-angle-right mr-1"></i>办理借书</a>
        <a href="${pageContext.request.contextPath}/borrow/toReturn" class="pl-4"><i class="fa fa-angle-right mr-1"></i>办理还书</a>
    </div>
    <a href="${pageContext.request.contextPath}/admin/updatePwd"><i class="fa fa-key mr-2"></i>修改密码</a>
</div>

<div class="content">
    <h4>借阅记录</h4>

    <div class="search-bar">
        <input type="text" placeholder="读者ID" name="readerId">
        <input type="text" placeholder="书籍ISBN" name="bookId">
        <select name="status">
            <option value="">全部状态</option>
            <option value="1">借阅中</option>
            <option value="0">已归还</option>
        </select>
        <button class="btn-search" onclick="submitSearch()">查询</button>
        <button class="btn-action" onclick="location.href='${pageContext.request.contextPath}/borrow/toAdd'">办理借书</button>
        <button class="btn-action" onclick="location.href='${pageContext.request.contextPath}/borrow/toReturn'">办理还书</button>
    </div>

    <table class="table">
        <col width="5%">
        <col width="20%">
        <col width="20%">
        <col width="10%">
        <col width="10%">
        <col width="10%">
        <col width="5%">
        <col width="5%">
        <col width="10%">
        <tr>
            <th>ID</th>
            <th>读者ID</th>
            <th>书籍ISBN</th>
            <th>书籍名称</th>
            <th>借阅时间</th>
            <th>应还时间</th>
            <th>状态</th>
            <th>逾期费用(元)</th>
            <th>操作</th>
        </tr>
        <c:forEach items="${list}" var="borrow">
            <tr>
                <td>${borrow.id}</td>
                <td>${borrow.readerId}</td>
                <td>${borrow.bookId}</td>
                <td>${borrow.bookName}</td>
                <td><fmt:formatDate value="${borrow.borrowTime}" pattern="yyyy/MM/dd"/></td>
                <td><fmt:formatDate value="${borrow.returnTime}" pattern="yyyy/MM/dd"/></td>
                <td>${borrow.brStatus==1?"借阅中":"已归还"}</td>
                <td>
                    <c:if test="${borrow.overdueFee > 0}">
                        <span style="color:red">${borrow.overdueFee}</span>
                    </c:if>
                    <c:if test="${borrow.overdueFee <= 0}">
                        ${borrow.overdueFee}
                    </c:if>
                </td>
                <td>
                    <c:if test="${borrow.brStatus == 1}">
                        <a href="${pageContext.request.contextPath}/borrow/doReturn?id=${borrow.id}" class="btn-return" onclick="return confirm('确定归还此书？')">还书</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/borrow/delete?id=${borrow.id}" class="btn-del" onclick="return confirm('确定删除该借阅记录？')">删除</a>
                </td>
            </tr>
        </c:forEach>
    </table>

    <div class="pagination">
        <c:if test="${pageNum>1}">
            <a href="${pageContext.request.contextPath}/borrow/list?pageNum=${pageNum-1}&readerId=${param.readerId}&bookId=${param.bookId}&status=${param.status}">上一页</a>
        </c:if>
        <span>第 ${pageNum} 页 / 共 ${totalPage} 页</span>
        <c:if test="${pageNum < totalPage}">
            <a href="${pageContext.request.contextPath}/borrow/list?pageNum=${pageNum+1}&readerId=${param.readerId}&bookId=${param.bookId}&status=${param.status}">下一页</a>
        </c:if>
    </div>
</div>

<script>
    function toggle(id){
        let obj = document.getElementById(id);
        obj.style.display = obj.style.display === "block" ? "none" : "block";
    }
    // 提交搜索表单
    function submitSearch() {
        const readerId = document.querySelector('input[name="readerId"]').value;
        const bookId = document.querySelector('input[name="bookId"]').value;
        const status = document.querySelector('select[name="status"]').value;

        let url = "${pageContext.request.contextPath}/borrow/list?pageNum=1";
        if(readerId) url += "&readerId=" + readerId;
        if(bookId) url += "&bookId=" + bookId;
        if(status) url += "&status=" + status;

        location.href = url;
    }
</script>
</body>
</html>