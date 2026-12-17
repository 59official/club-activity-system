<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>管理后台 · 社团活动报名与签到管理系统</title>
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
  <div class="stat">
    <div class="box"><div class="num">${activityCount}</div><div class="lab">已通过的活动</div></div>
    <div class="box"><div class="num">${regCount}</div><div class="lab">总报名人次</div></div>
    <div class="box"><div class="num">${signedCount}</div><div class="lab">已签到人次</div></div>
    <div class="box"><div class="num">${pendingCount}</div><div class="lab">待审核活动申请</div></div>
    <div class="box"><div class="num">${ongoingCount}</div><div class="lab">进行中的活动</div></div>
  </div>
  <div class="stat" style="margin-top:16px">
    <div class="box"><div class="num">${clubCount}</div><div class="lab">社团数</div></div>
    <div class="box"><div class="num">${studentCount}</div><div class="lab">学生账号</div></div>
    <div class="box"><div class="num">${pendingClubApplyCount}</div><div class="lab">待审核入团申请</div></div>
    <div class="box"><div class="num">${announcementCount}</div><div class="lab">系统公告</div></div>
  </div>
  <div class="card" style="margin-top:18px">
    <h2>管理功能</h2>
    <p>
      <a class="btn" href="${pageContext.request.contextPath}/admin/ongoing">进行中的活动（${ongoingCount}）</a>
      <a class="btn" href="${pageContext.request.contextPath}/admin/activities">活动申请审核（${pendingCount}）</a>
      <a class="btn" href="${pageContext.request.contextPath}/admin/clubs">社团管理（${clubCount}）</a>
      <a class="btn" href="${pageContext.request.contextPath}/admin/users">学生账号管理（${studentCount}）</a>
      <a class="btn" href="${pageContext.request.contextPath}/admin/announcements">公告管理（${announcementCount}）</a>
    </p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
