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
    <h2>学生账号管理</h2>
    <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>
    <table>
      <thead><tr><th>账号</th><th>姓名</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="u" items="${users}">
        <tr>
          <td>${u.username}</td>
          <td>${u.realName}</td>
          <td>
            <c:choose>
              <c:when test="${u.enabled == 1}"><span class="tag open">启用</span></c:when>
              <c:otherwise><span class="tag ended">禁用</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline">
              <input type="hidden" name="id" value="${u.id}">
              <button class="btn ${u.enabled == 1 ? 'danger' : 'ok'}" type="submit">${u.enabled == 1 ? '禁用' : '启用'}</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
