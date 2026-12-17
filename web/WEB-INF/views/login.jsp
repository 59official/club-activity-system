<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
  <c:if test="${not empty param.reg}"><div class="msg ok">✅ 注册成功，请用新账号登录</div></c:if>
  <c:if test="${not empty param.err}"><div class="msg err">用户名或密码错误</div></c:if>
  <c:if test="${not empty param.msg}"><div class="msg err">${param.msg}</div></c:if>
  <c:if test="${not empty errors['_form']}"><div class="msg err">${errors['_form']}</div></c:if>
  <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
    <label for="username">用户名</label>
    <input type="text" id="username" name="username" placeholder="请输入用户名" autocomplete="off" autofocus
           value="<c:out value='${username}'/>" class="${not empty errors.username ? 'invalid' : ''}">
    <c:if test="${not empty errors.username}"><div class="err-msg">${errors.username}</div></c:if>
    <label for="password">密码</label>
    <input type="password" id="password" name="password" placeholder="请输入密码"
           class="${not empty errors.password ? 'invalid' : ''}">
    <c:if test="${not empty errors.password}"><div class="err-msg">${errors.password}</div></c:if>
    <button type="submit">登 录</button>
  </form>
  <div class="auth-link">还没有学生账号？<a href="${pageContext.request.contextPath}/register">注册学生账号</a></div>
  <div class="tip">
    演示账号：<b>admin</b>（管理员）· <b>leader1</b> / <b>leader2</b>（社团负责人）<br>
    学生：<b>student1~4</b>　密码均为 <b>123456</b>
  </div>
</div>
</body>
</html>
