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
    <h2>我的报名</h2>
    <c:if test="${empty list}"><div class="msg">你还没有报名任何活动</div></c:if>
    <table>
      <thead><tr><th>活动</th><th>社团</th><th>活动时间</th><th>报名时间</th><th>签到状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${list}">
        <tr>
          <td>${r.activityTitle}</td>
          <td>${r.clubName}</td>
          <td><fmt:formatDate value="${r.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td><fmt:formatDate value="${r.registeredAt}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>
            <c:choose>
              <c:when test="${r.status == 'REGISTERED'}">已报名未签到</c:when>
              <c:when test="${r.status == 'SIGNED'}">已签到</c:when>
              <c:otherwise>缺席</c:otherwise>
            </c:choose>
          </td>
          <td><a href="${pageContext.request.contextPath}/activity/${r.activityId}">查看活动</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
