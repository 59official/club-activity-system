<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>社团广场 · 社团活动报名与签到管理系统</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/club.css">
</head>
<body>
<div class="topbar">
  <div class="brand">社团活动报名与签到管理系统</div>
  <div class="links">
    <c:if test="${not empty sessionScope.user}">
      <a href="${pageContext.request.contextPath}/activities">活动大厅</a>
      <a href="${pageContext.request.contextPath}/student/clubs">社团广场</a>
      <a href="${pageContext.request.contextPath}/student/myRegistrations">我的报名</a>
      <a href="${pageContext.request.contextPath}/student/signIn">现场签到</a>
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
    <h2>社团广场</h2>
    <c:if test="${not empty param.msg}">
      <div class="msg"><c:out value="${param.msg}"/></div>
    </c:if>
    <form class="searchbar" method="get" action="${pageContext.request.contextPath}/student/clubs">
      <input class="grow" type="text" name="keyword" placeholder="搜索社团名称 / 简介" value="${keyword}">
      <button class="btn" type="submit">🔍 搜索</button>
      <a class="btn ghost" href="${pageContext.request.contextPath}/student/clubs">重置</a>
    </form>
    <p class="muted">共 ${total} 个社团，点击「加入社团」即可成为社员</p>

    <c:if test="${empty clubs}">
      <div class="empty"><div class="big">🏛️</div>没有找到符合条件的社团</div>
    </c:if>

    <div class="grid">
      <c:forEach var="c" items="${clubs}">
        <div class="activity-card">
          <div class="ac-top">
            <div>
              <div class="ac-club">社团</div>
              <h3>${c.name}</h3>
            </div>
            <c:choose>
              <c:when test="${c.joined > 0}"><span class="tag open">已加入</span></c:when>
              <c:otherwise><span class="tag muted">未加入</span></c:otherwise>
            </c:choose>
          </div>
          <div class="ac-meta">
            <span>👤</span><b>负责人：${empty c.leaderName ? '—' : c.leaderName}</b>
            <span>📝</span><b>${empty c.description ? '暂无简介' : c.description}</b>
          </div>
          <div class="ac-quota">
            <span class="muted">成员 <b style="color:var(--ink)">${c.memberCount}</b> 人</span>
            <c:choose>
              <c:when test="${c.joined > 0}">
                <form method="post" action="${pageContext.request.contextPath}/student/club/quit" style="margin:0">
                  <input type="hidden" name="clubId" value="${c.id}">
                  <button class="btn ghost" type="submit">退出社团</button>
                </form>
              </c:when>
              <c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/student/club/join" style="margin:0">
                  <input type="hidden" name="clubId" value="${c.id}">
                  <button class="btn" type="submit">加入社团</button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </c:forEach>
    </div>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
