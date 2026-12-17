<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>活动大厅 · 社团活动报名与签到管理系统</title>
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
    <h2>活动大厅</h2>
    <form class="searchbar" method="get" action="${pageContext.request.contextPath}/activities">
      <select name="clubId">
        <option value="">全部社团</option>
        <c:forEach var="c" items="${requestScope.clubs}">
          <option value="${c.id}" ${c.id == clubId ? 'selected' : ''}>${c.name}</option>
        </c:forEach>
      </select>
      <input class="grow" type="text" name="keyword" value="${keyword}" placeholder="搜索活动名称 / 说明">
      <button class="btn" type="submit">🔍 搜索</button>
      <a class="btn ghost" href="${pageContext.request.contextPath}/activities">重置</a>
    </form>
    <c:if test="${empty list}">
      <div class="empty"><div class="big">📭</div>暂无活动，试试调整筛选条件或换个社团</div>
    </c:if>
    <div class="grid">
      <c:forEach var="a" items="${list}">
        <div class="activity-card">
          <div class="ac-top">
            <div>
              <div class="ac-club">主办社团 · ${a.clubName}</div>
              <h3>${a.title}</h3>
            </div>
            <c:choose>
              <c:when test="${a.regOpen == 1 && a.status == 0}"><span class="tag open">报名中</span></c:when>
              <c:when test="${a.regOpen == 0 && a.status == 0}"><span class="tag full">名额已满</span></c:when>
              <c:when test="${a.status == 1}"><span class="tag info">进行中</span></c:when>
              <c:when test="${a.status == 2}"><span class="tag ended">已结束</span></c:when>
              <c:when test="${a.status == 4}"><span class="tag archived">已终止</span></c:when>
              <c:otherwise><span class="tag archived">已归档</span></c:otherwise>
            </c:choose>
          </div>
          <div class="ac-meta">
            <span>🕐</span><b><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></b>
            <span>📍</span><b>${a.location}</b>
            <span>📅</span><b>截止 <fmt:formatDate value="${a.regDeadline}" pattern="MM-dd HH:mm"/></b>
          </div>
          <div class="ac-quota">
            <span class="muted">名额 <b style="color:var(--ink)">${a.registeredCount}</b> / ${a.quota}</span>
            <a class="btn" href="${pageContext.request.contextPath}/activity/${a.id}">查看详情</a>
          </div>
          <div class="quota-bar"><i style="width:${a.quota == 0 ? 0 : (a.registeredCount * 100 / a.quota)}%"></i></div>
        </div>
      </c:forEach>
    </div>
    <div class="pager">
      <c:forEach begin="1" end="${totalPages}" var="p">
        <a class="${p == page ? 'cur' : ''}" href="${pageContext.request.contextPath}/activities?page=${p}&clubId=${clubId}&keyword=${keyword}">${p}</a>
      </c:forEach>
    </div>
    <p class="muted" style="text-align:right">共 ${total} 个活动 · 第 ${page} / ${totalPages} 页</p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
