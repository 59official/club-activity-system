<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>进行中的活动 · 社团活动报名与签到管理系统</title>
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
    <h2>进行中的活动 <span class="tag open">${list.size()} 个</span></h2>
    <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
    <div class="field-hint" style="margin-top:0">这里列出已通过审核、尚未结束的活动（报名中 / 进行中）。如活动存在违规或其它原因需要停止，可在此终止：终止后活动将从活动大厅下架，不再接受报名与签到。</div>

    <c:if test="${empty list}">
      <div class="empty">暂无进行中的活动</div>
    </c:if>

    <c:if test="${not empty list}">
    <table>
      <thead>
      <tr>
        <th style="width:22%">活动</th>
        <th style="width:14%">主办社团 / 负责人</th>
        <th style="width:20%">时间 · 地点</th>
        <th>名额</th>
        <th>状态</th>
        <th style="width:14%">操作</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <tr>
          <td>
            <div style="font-weight:700;font-size:14.5px">${a.title}</div>
            <div class="muted" style="font-size:12.5px;margin-top:4px"><a href="${pageContext.request.contextPath}/activity/${a.id}">查看详情</a></div>
          </td>
          <td style="font-size:13px;line-height:1.8">
            <div>${a.clubName}</div>
            <div class="muted">负责人：<c:out value="${a.leaderName}"/></div>
          </td>
          <td style="font-size:13px;line-height:1.8">
            <div><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></div>
            <div><c:out value="${a.location}"/></div>
          </td>
          <td>${a.registeredCount} / ${a.quota}</td>
          <td>
            <c:choose>
              <c:when test="${a.status == 1}"><span class="tag info">进行中</span></c:when>
              <c:when test="${a.regOpen == 1}"><span class="tag open">报名中</span></c:when>
              <c:otherwise><span class="tag full">名额已满</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <form method="post" action="${pageContext.request.contextPath}/admin/ongoing" style="display:inline"
                  onsubmit="return confirm('确认终止该活动？终止后活动将从活动大厅下架，不能继续报名和签到。');">
              <input type="hidden" name="action" value="terminate">
              <input type="hidden" name="id" value="${a.id}">
              <button class="btn danger" type="submit">终止活动</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    </c:if>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
