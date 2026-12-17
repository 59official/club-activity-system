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
    <h2>社团广场</h2>
    <c:if test="${not empty param.msg}">
      <div class="msg"><c:out value="${param.msg}"/></div>
    </c:if>
    <form class="searchbar" method="get" action="${pageContext.request.contextPath}/student/clubs">
      <input class="grow" type="text" name="keyword" placeholder="搜索社团名称 / 简介" value="${keyword}">
      <button class="btn" type="submit">🔍 搜索</button>
      <a class="btn ghost" href="${pageContext.request.contextPath}/student/clubs">重置</a>
    </form>
    <p class="muted">共 ${total} 个社团。想加入哪个社团就点「申请加入」，等社团负责人审核通过后你就正式成为社员啦。
      你还有 <a href="${pageContext.request.contextPath}/student/myClubs"><b>${pendingCount}</b> 条待审核的入团申请</a>可以查看进度。</p>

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
              <c:when test="${c.applyStatus == 'PENDING'}"><span class="tag full">待审核</span></c:when>
              <c:when test="${c.applyStatus == 'REJECTED'}"><span class="tag ended">已驳回</span></c:when>
              <c:otherwise><span class="tag muted">未加入</span></c:otherwise>
            </c:choose>
          </div>
          <div class="ac-meta">
            <span>👤</span><b>负责人：${empty c.leaderName ? '—' : c.leaderName}</b>
            <span>📝</span><b>${empty c.description ? '暂无简介' : c.description}</b>
          </div>

          <c:if test="${c.applyStatus == 'REJECTED' and not empty c.applyRemark}">
            <div class="err-msg" style="margin:6px 0 2px">驳回理由：<c:out value="${c.applyRemark}"/></div>
          </c:if>

          <div class="ac-quota" style="flex-direction:column;align-items:stretch;gap:8px">
            <span class="muted">成员 <b style="color:var(--ink)">${c.memberCount}</b> 人</span>

            <c:choose>
              <c:when test="${c.joined > 0}">
                <form method="post" action="${pageContext.request.contextPath}/student/club/quit" style="margin:0;text-align:right">
                  <input type="hidden" name="clubId" value="${c.id}">
                  <button class="btn ghost" type="submit">退出社团</button>
                </form>
              </c:when>
              <c:when test="${c.applyStatus == 'PENDING'}">
                <form method="post" action="${pageContext.request.contextPath}/student/club/apply" style="margin:0;text-align:right">
                  <input type="hidden" name="clubId" value="${c.id}">
                  <input type="hidden" name="action" value="withdraw">
                  <button class="btn ghost" type="submit">撤回申请（等待审核中）</button>
                </form>
              </c:when>
              <c:otherwise>
                <form method="post" action="${pageContext.request.contextPath}/student/club/apply" style="margin:0">
                  <input type="hidden" name="clubId" value="${c.id}">
                  <input type="text" name="reason" maxlength="200" placeholder="想加入的理由（选填，不超过 200 字）" style="margin-bottom:6px">
                  <div style="text-align:right"><button class="btn" type="submit">${c.applyStatus == 'REJECTED' ? '重新申请' : '申请加入'}</button></div>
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
