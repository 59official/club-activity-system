<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body>
<div class="topbar">
  <div class="brand">社团活动报名与签到管理系统</div>
  <div class="links">
    <c:if test="${not empty sessionScope.user}">
      <a href="${pageContext.request.contextPath}/activities">活动大厅</a>
      <c:choose>
        <c:when test="${sessionScope.user.role == 'admin'}">
          <a href="${pageContext.request.contextPath}/admin/dashboard">管理后台</a>
        </c:when>
        <c:when test="${sessionScope.user.role == 'leader'}">
          <a href="${pageContext.request.contextPath}/leader/activities">我的活动</a>
      <a href="${pageContext.request.contextPath}/leader/members">社团成员</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/student/clubs">社团广场</a>
      <a href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a>
          <a href="${pageContext.request.contextPath}/student/signIn">现场签到</a>
        </c:otherwise>
      </c:choose>
      <a href="${pageContext.request.contextPath}/logout">退出(${sessionScope.user.realName})</a>
    </c:if>
    <span id="online" style="color:#bdc3c7;font-size:13px">在线: <span id="ocnt">…</span></span>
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
    <h2>发布活动</h2>
    <c:if test="${not empty msg}"><div class="msg err">${msg}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/leader/publish">
      <label>活动名称</label>
      <input type="text" name="title" required>
      <label>活动说明</label>
      <textarea name="content" rows="3"></textarea>
      <label>活动时间</label>
      <input type="datetime-local" name="activityTime" required>
      <label>活动地点</label>
      <input type="text" name="location" required>
      <label>名额上限</label>
      <input type="text" name="quota" required>
      <label>报名截止时间</label>
      <input type="datetime-local" name="regDeadline" required>
      <button class="btn" type="submit" style="margin-top:14px">发布</button>
      <a class="btn" href="${pageContext.request.contextPath}/leader/activities">取消</a>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
