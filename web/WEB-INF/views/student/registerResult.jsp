<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>报名结果 · 社团活动报名与签到管理系统</title>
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
  <div class="card" style="max-width:520px;margin:40px auto">
    <c:choose>
      <c:when test="${msg == 'OK' && action == 'cancel'}">
        <div class="result-banner ok">
          <div class="rb-icon">👋</div>
          <div class="rb-title">已取消报名</div>
          <div class="rb-sub">名额已释放，如需参加请重新报名</div>
        </div>
      </c:when>
      <c:when test="${msg == 'OK'}">
        <div class="result-banner ok">
          <div class="rb-icon">🎉</div>
          <div class="rb-title">报名成功！</div>
          <div class="rb-sub">活动开始前请留意短信 / 站内提醒，按时到场</div>
        </div>
      </c:when>
      <c:otherwise>
        <div class="result-banner err">
          <div class="rb-icon">😕</div>
          <div class="rb-title">${action == 'cancel' ? '取消报名失败' : '报名未成功'}</div>
          <div class="rb-sub">${msg}</div>
        </div>
      </c:otherwise>
    </c:choose>
    <p style="text-align:center">
      <a class="btn btn-lg" href="${pageContext.request.contextPath}/activities">返回活动大厅</a>
      <a class="btn ghost btn-lg" href="${pageContext.request.contextPath}/student/myRegistrations">查看我的报名</a>
    </p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
