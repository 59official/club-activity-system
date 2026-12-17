<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>学生注册 - 社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body class="login-page">
<div class="login-box" style="max-width:460px">
  <div class="logo">
    <h1>学生账号注册</h1>
    <p>STUDENT REGISTRATION</p>
  </div>
  <form method="post" action="${pageContext.request.contextPath}/register" novalidate>
    <label for="username">用户名<span class="req">*</span></label>
    <input type="text" id="username" name="username" placeholder="3–20 位字母、数字或下划线"
           value="<c:out value='${form.username}'/>" class="${not empty errors.username ? 'invalid' : ''}"
           autocomplete="off" autofocus>
    <c:if test="${not empty errors.username}"><div class="err-msg">${errors.username}</div></c:if>

    <label for="realName">真实姓名<span class="req">*</span></label>
    <input type="text" id="realName" name="realName" placeholder="2–20 个字，方便负责人核对签到"
           value="<c:out value='${form.realName}'/>" class="${not empty errors.realName ? 'invalid' : ''}">
    <c:if test="${not empty errors.realName}"><div class="err-msg">${errors.realName}</div></c:if>

    <label for="password">密码<span class="req">*</span></label>
    <input type="password" id="password" name="password" placeholder="至少 6 位"
           class="${not empty errors.password ? 'invalid' : ''}">
    <c:if test="${not empty errors.password}"><div class="err-msg">${errors.password}</div></c:if>

    <label for="confirm">确认密码<span class="req">*</span></label>
    <input type="password" id="confirm" name="confirm" placeholder="再输入一次密码"
           class="${not empty errors.confirm ? 'invalid' : ''}">
    <c:if test="${not empty errors.confirm}"><div class="err-msg">${errors.confirm}</div></c:if>

    <button type="submit">注 册</button>
  </form>
  <div class="auth-link">已经有账号了？<a href="${pageContext.request.contextPath}/login">返回登录</a></div>
  <div class="tip">
    注册后即可报名活动、加入社团、现场签到。<br>
    注册成功后会回到登录页，请用新账号登录。
  </div>
</div>
</body>
</html>
