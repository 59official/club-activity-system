<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>个人中心 · 社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body>
<div class="topbar">
  <div class="brand">社团活动报名与签到管理系统</div>
    <div class="links">
    <c:if test="${not empty sessionScope.user}">
      <c:choose>
        <c:when test="${sessionScope.user.role == 'admin'}">
          <a href="${pageContext.request.contextPath}/admin/dashboard">管理后台</a>
          <a href="${pageContext.request.contextPath}/admin/ongoing">进行中的活动</a>
          <a href="${pageContext.request.contextPath}/admin/activities">活动审核</a>
          <a href="${pageContext.request.contextPath}/admin/clubs">社团管理</a>
          <a href="${pageContext.request.contextPath}/admin/users">学生账号</a>
          <a href="${pageContext.request.contextPath}/admin/announcements">公告管理</a>
          <a href="${pageContext.request.contextPath}/announcements">公告</a>
          <a href="${pageContext.request.contextPath}/profile">个人中心</a>
        </c:when>
        <c:when test="${sessionScope.user.role == 'leader'}">
          <a href="${pageContext.request.contextPath}/leader/activities">我的活动</a>
          <a href="${pageContext.request.contextPath}/leader/clubApplies">入团申请</a>
          <a href="${pageContext.request.contextPath}/leader/members">社团成员</a>
          <a href="${pageContext.request.contextPath}/activities">活动大厅</a>
          <a href="${pageContext.request.contextPath}/announcements">公告</a>
          <a href="${pageContext.request.contextPath}/profile">个人中心</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/activities">活动大厅</a>
          <a href="${pageContext.request.contextPath}/student/clubs">社团广场</a>
          <a href="${pageContext.request.contextPath}/student/myClubs">我的社团</a>
          <a href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a>
          <a href="${pageContext.request.contextPath}/student/signIn">现场签到</a>
          <a href="${pageContext.request.contextPath}/announcements">公告</a>
          <a href="${pageContext.request.contextPath}/profile">个人中心</a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/logout">退出(${sessionScope.user.realName})</a>
    </c:if>
    <span id="online">在线: <b id="ocnt">…</b></span>
  </div>
</div>
<script>
setInterval(function(){
  fetch("${pageContext.request.contextPath}/online").then(function(r){return r.json()}).then(function(d){
    document.getElementById("ocnt").textContent = d.online;
  }).catch(function(){});
}, 5000);
</script>

<div class="container">
  <div class="card">
    <h2>我的账号</h2>
    <table>
      <tbody>
        <tr><th style="width:120px">登录名</th><td>${sessionScope.user.username}</td></tr>
        <tr><th>姓名</th><td>${sessionScope.user.realName}</td></tr>
        <tr><th>角色</th><td>
          <c:choose>
            <c:when test="${sessionScope.user.role == 'admin'}">管理员</c:when>
            <c:when test="${sessionScope.user.role == 'leader'}">社团负责人</c:when>
            <c:otherwise>学生</c:otherwise>
          </c:choose>
        </td></tr>
      </tbody>
    </table>
  </div>

  <div class="card">
    <h2>修改密码</h2>
    <c:if test="${not empty err}"><div class="msg err"><c:out value="${err}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/profile">
      <label for="op">原密码 <span class="req">*</span></label>
      <input type="password" id="op" name="oldPassword" placeholder="请输入当前密码">
      <label for="np">新密码 <span class="req">*</span></label>
      <input type="password" id="np" name="newPassword" placeholder="6–32 位">
      <label for="cp">确认新密码 <span class="req">*</span></label>
      <input type="password" id="cp" name="confirmPassword" placeholder="再输入一次新密码">
      <button class="btn" type="submit" style="margin-top:14px">保存新密码</button>
    </form>
    <p class="field-hint">改完密码会用新密码重新登录一次。</p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
