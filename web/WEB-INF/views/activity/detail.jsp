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
        </c:when>
        <c:otherwise>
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
    <h2>${activity.title}</h2>
    <table>
      <tr><th style="width:120px">所属社团</th><td>${activity.clubName}</td></tr>
      <tr><th>活动时间</th><td><fmt:formatDate value="${activity.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td></tr>
      <tr><th>活动地点</th><td>${activity.location}</td></tr>
      <tr><th>名额上限</th><td>${activity.quota} 人（已报名 ${activity.registeredCount} 人）</td></tr>
      <tr><th>报名截止</th><td><fmt:formatDate value="${activity.regDeadline}" pattern="yyyy-MM-dd HH:mm"/></td></tr>
      <tr><th>活动说明</th><td>${activity.content}</td></tr>
    </table>
    <c:choose>
      <c:when test="${not empty msg}"><div class="msg">${msg}</div></c:when>
      <c:otherwise>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && activity.regOpen == 1 && activity.status == 0}">
          <form method="post" action="${pageContext.request.contextPath}/student/register/${activity.id}" style="margin-top:14px">
            <button class="btn" type="submit">立即报名</button>
          </form>
        </c:if>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && activity.status == 1}">
          <p style="margin-top:14px"><a class="btn" href="${pageContext.request.contextPath}/student/signIn?activityId=${activity.id}">前往现场签到</a></p>
        </c:if>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
