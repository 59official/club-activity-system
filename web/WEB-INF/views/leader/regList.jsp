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
    <h2>报名名单（活动ID: ${activityId}）</h2>
    <p>
      <a class="btn ok" href="${pageContext.request.contextPath}/leader/export/${activityId}">导出签到表(CSV)</a>
    </p>
    <c:if test="${empty list}"><div class="msg">暂无报名</div></c:if>
    <table>
      <thead><tr><th>姓名</th><th>账号</th><th>报名时间</th><th>签到状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${list}">
        <tr>
          <td>${r.realName}</td>
          <td>${r.userName}</td>
          <td><fmt:formatDate value="${r.registeredAt}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>
            <c:choose>
              <c:when test="${r.status == 'REGISTERED'}">已报名未签到</c:when>
              <c:when test="${r.status == 'SIGNED'}">已签到</c:when>
              <c:otherwise>缺席</c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:if test="${r.status == 'REGISTERED'}">
              <form method="post" action="${pageContext.request.contextPath}/leader/sign" style="display:inline">
                <input type="hidden" name="regId" value="${r.id}">
                <input type="hidden" name="action" value="signed">
                <button class="btn ok" type="submit">确认签到</button>
              </form>
              <form method="post" action="${pageContext.request.contextPath}/leader/sign" style="display:inline">
                <input type="hidden" name="regId" value="${r.id}">
                <input type="hidden" name="action" value="absent">
                <button class="btn danger" type="submit">标记缺席</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <p><a href="${pageContext.request.contextPath}/leader/activities">返回我的活动</a></p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
