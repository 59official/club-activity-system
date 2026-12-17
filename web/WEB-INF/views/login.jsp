<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>登录 - 社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body class="login-page">
<div class="login-box">
  <div class="logo">
    <h1>社团活动报名与签到管理系统</h1>
    <p>CLUB ACTIVITY MANAGEMENT SYSTEM</p>
  </div>
  <c:if test="${not empty param.err}"><div class="msg err">用户名或密码错误</div></c:if>
  <c:if test="${not empty param.msg}"><div class="msg err">${param.msg}</div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <label for="username">用户名</label>
    <input type="text" id="username" name="username" placeholder="请输入用户名" autocomplete="off" required autofocus>
    <label for="password">密码</label>
    <input type="password" id="password" name="password" placeholder="请输入密码" required>
    <button type="submit">登 录</button>
  </form>
  <div class="tip">
    演示账号：<b>admin</b>（管理员）· <b>leader1</b>（计算机协会）· <b>leader2</b>（青志协）<br>
    学生：<b>student1~4</b>　密码均为 <b>123456</b>
  </div>
</div>
</body>
</html>
