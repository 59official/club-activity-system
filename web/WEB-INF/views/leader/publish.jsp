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
    <h2>申请发布活动</h2>
    <div class="field-hint" style="margin-top:0">提交后由社团管理员审核，审核通过后活动才会出现在活动大厅并接受报名。</div>
    <div style="margin:12px 0 14px"><span class="muted">主办社团：</span><b>${club.name}</b><span class="muted">　申请人：${sessionScope.user.realName}</span></div>
    <c:if test="${not empty errors['_form']}"><div class="msg err">${errors['_form']}</div></c:if>
    <c:if test="${not empty msg}"><div class="msg err">${msg}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/leader/publish" novalidate>
      <label for="title">活动名称<span class="req">*</span></label>
      <input type="text" id="title" name="title" placeholder="例如：Java Web 入门训练营"
             value="<c:out value='${form.title}'/>" class="${not empty errors.title ? 'invalid' : ''}">
      <c:if test="${not empty errors.title}"><div class="err-msg">${errors.title}</div></c:if>

      <label for="content">活动说明</label>
      <textarea id="content" name="content" rows="3" placeholder="活动内容简介（选填，最多 500 字）"
                class="${not empty errors.content ? 'invalid' : ''}"><c:out value="${form.content}"/></textarea>
      <c:if test="${not empty errors.content}"><div class="err-msg">${errors.content}</div></c:if>

      <label for="activityTime">活动时间<span class="req">*</span></label>
      <input type="datetime-local" id="activityTime" name="activityTime"
             value="<c:out value='${form.activityTime}'/>" class="${not empty errors.activityTime ? 'invalid' : ''}">
      <c:if test="${not empty errors.activityTime}"><div class="err-msg">${errors.activityTime}</div></c:if>

      <label for="location">活动地点<span class="req">*</span></label>
      <input type="text" id="location" name="location" placeholder="例如：教学楼 A302"
             value="<c:out value='${form.location}'/>" class="${not empty errors.location ? 'invalid' : ''}">
      <c:if test="${not empty errors.location}"><div class="err-msg">${errors.location}</div></c:if>

      <label for="quota">名额上限<span class="req">*</span></label>
      <input type="text" id="quota" name="quota" inputmode="numeric" placeholder="例如：30"
             value="<c:out value='${form.quota}'/>" class="${not empty errors.quota ? 'invalid' : ''}">
      <c:if test="${not empty errors.quota}"><div class="err-msg">${errors.quota}</div></c:if>

      <label for="regDeadline">报名截止时间<span class="req">*</span></label>
      <input type="datetime-local" id="regDeadline" name="regDeadline"
             value="<c:out value='${form.regDeadline}'/>" class="${not empty errors.regDeadline ? 'invalid' : ''}">
      <div class="field-hint">报名截止时间须早于活动时间，且晚于当前时间。</div>
      <c:if test="${not empty errors.regDeadline}"><div class="err-msg">${errors.regDeadline}</div></c:if>

      <div style="margin-top:16px">
        <button class="btn" type="submit">提交申请</button>
        <a class="btn ghost" href="${pageContext.request.contextPath}/leader/activities">取消</a>
      </div>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
