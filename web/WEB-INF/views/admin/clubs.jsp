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
      <a href="${pageContext.request.contextPath}/admin/activities">活动审核</a>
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
    <h2>社团管理</h2>
    <c:if test="${not empty msg}"><div class="msg">${msg}</div></c:if>
    <table>
      <thead><tr><th>社团</th><th>负责人</th><th>发布权限</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="c" items="${clubs}">
        <tr>
          <td>${c.name}</td>
          <td>负责人ID ${c.leaderId}</td>
          <td>
            <c:choose>
              <c:when test="${c.publishPermission == 1}"><span class="tag open">已通过</span></c:when>
              <c:otherwise><span class="tag full">待审核</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:if test="${c.publishPermission != 1}">
              <form method="post" action="${pageContext.request.contextPath}/admin/clubs" style="display:inline">
                <input type="hidden" name="action" value="approve">
                <input type="hidden" name="id" value="${c.id}">
                <button class="btn ok" type="submit">通过审核</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
  <div class="card">
    <h2>创建社团（同时创建负责人账号）</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/clubs">
      <input type="hidden" name="action" value="create">
      <label>社团名称</label>
      <input type="text" name="name" required>
      <label>社团简介</label>
      <textarea name="description" rows="2"></textarea>
      <label>负责人登录名</label>
      <input type="text" name="leaderUsername" required>
      <label>负责人初始密码</label>
      <input type="text" name="leaderPassword" required>
      <label>负责人姓名</label>
      <input type="text" name="leaderRealName" required>
      <button class="btn" type="submit">创建</button>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
