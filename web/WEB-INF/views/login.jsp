<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>登录 · 社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body>
<div class="topbar">
  <div class="brand">社团活动报名与签到管理系统</div>
  <div class="links"><span id="online" style="color:#cdd6ff;font-size:13px">在线: <b id="ocnt">…</b></span></div>
</div>
<script>
setInterval(function(){
  fetch("${pageContext.request.contextPath}/online").then(function(r){return r.json()}).then(function(d){
    document.getElementById("ocnt").textContent = d.online;
  }).catch(function(){});
}, 5000);
</script>

<div class="container login-wrap">
  <div class="login-hero">
    <div class="lh-title">欢迎来到社团活动中心 🎉</div>
    <div class="lh-sub">浏览活动 · 一键报名 · 现场扫码签到 · 报名记录随时可查</div>
    <div class="lh-demo">
      演示账号：<br>
      <b>admin / 123456</b>（管理员）·
      <b>leader1 / 123456</b>（计算机协会负责人）·
      <b>leader2 / 123456</b>（青志协负责人）·<br>
      <b>student1~4 / 123456</b>（学生）
    </div>
  </div>
  <div class="card">
    <h2>账号登录</h2>
    <c:if test="${not empty param.err}"><div class="msg err">用户名或密码错误，请重试</div></c:if>
    <c:if test="${not empty param.msg}"><div class="msg err">${param.msg}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
      <label>用户名</label>
      <input type="text" name="username" placeholder="请输入用户名" required autofocus>
      <label>密码</label>
      <input type="password" name="password" placeholder="请输入密码" required>
      <button class="btn btn-lg" type="submit" style="width:100%;margin-top:18px">登 录</button>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
