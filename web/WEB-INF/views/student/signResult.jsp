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
  <div class="card" style="max-width:520px;margin:40px auto">
    <c:choose>
      <c:when test="${msg == 'OK'}">
        <div class="result-banner ok">
          <div class="rb-icon">✅</div>
          <div class="rb-title">签到成功！</div>
          <div class="rb-sub">感谢准时到场，本次活动已记录</div>
        </div>
      </c:when>
      <c:otherwise>
        <div class="result-banner err">
          <div class="rb-icon">😕</div>
          <div class="rb-title">签到未成功</div>
          <div class="rb-sub">${msg}</div>
        </div>
      </c:otherwise>
    </c:choose>
    <c:if test="${msg != 'OK' && not empty activityId}">
      <form method="post" action="${pageContext.request.contextPath}/student/signIn" novalidate style="margin:12px 0 6px">
        <input type="hidden" name="activityId" value="${activityId}">
        <label for="code">重新输入签到码</label>
        <input class="code-input" type="text" id="code" name="code" maxlength="6" value="<c:out value='${code}'/>" placeholder="······">
        <button class="btn btn-lg" type="submit" style="width:100%;margin-top:14px">✅ 再次签到</button>
      </form>
    </c:if>
    <p style="text-align:center">
      <a class="btn btn-lg" href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a>
      <a class="btn ghost btn-lg" href="${pageContext.request.contextPath}/activities">活动大厅</a>
    </p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
