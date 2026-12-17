<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>${activity.title} · 社团活动报名与签到管理系统</title>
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
    <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:12px;flex-wrap:wrap">
      <div>
        <div class="ac-club" style="color:var(--brand);font-size:12.5px;font-weight:700;text-transform:uppercase;letter-spacing:.4px">主办社团 · ${activity.clubName}</div>
        <h2 style="margin:4px 0 0">${activity.title}</h2>
      </div>
      <c:if test="${activity.auditStatus != 'APPROVED'}">
        <span class="tag ${activity.auditStatus == 'PENDING' ? 'info' : 'ended'}">${activity.auditStatus == 'PENDING' ? '待审核' : '已驳回'}</span>
      </c:if>
      <c:if test="${activity.auditStatus == 'APPROVED'}">
      <c:choose>
        <c:when test="${activity.status == 4}"><span class="tag archived">已终止</span></c:when>
        <c:when test="${activity.status == 1}"><span class="tag info">进行中</span></c:when>
        <c:when test="${activity.status == 2}"><span class="tag ended">已结束</span></c:when>
        <c:when test="${activity.regOpen == 0 && activity.status == 0}"><span class="tag full">名额已满</span></c:when>
        <c:otherwise><span class="tag open">报名中</span></c:otherwise>
      </c:choose>
      </c:if>
    </div>
    <c:if test="${activity.auditStatus != 'APPROVED'}">
      <div class="msg err">
        <c:choose>
          <c:when test="${activity.auditStatus == 'PENDING'}">该活动申请正在等待社团管理员审核，审核通过后才会出现在活动大厅并接受报名。<c:if test="${not empty activity.auditRemark}">　意见：<c:out value="${activity.auditRemark}"/></c:if></c:when>
          <c:otherwise>该活动申请未通过社团管理员审核，未公开发布。　驳回理由：<c:out value="${empty activity.auditRemark ? '未通过社团管理员审核' : activity.auditRemark}"/></c:otherwise>
        </c:choose>
      </div>
    </c:if>
    <c:if test="${activity.status == 4}">
      <div class="msg err">该活动已被社团管理员终止，已从活动大厅下架，不再接受报名与签到。</div>
    </c:if>
    <div class="kv">
      <div class="k">主办社团</div><div class="v">${activity.clubName}<span class="muted">　申请人：<c:out value="${activity.leaderName}"/></span></div>
      <div class="k">活动时间</div><div class="v"><fmt:formatDate value="${activity.activityTime}" pattern="yyyy-MM-dd HH:mm"/></div>
      <div class="k">活动地点</div><div class="v">${activity.location}</div>
      <div class="k">名额上限</div>
      <div class="v">
        ${activity.quota} 人（已报名 <b style="color:var(--brand)">${activity.registeredCount}</b> 人）
        <div class="quota-bar" style="max-width:340px;margin-top:8px"><i style="width:${activity.quota == 0 ? 0 : (activity.registeredCount * 100 / activity.quota)}%"></i></div>
      </div>
      <div class="k">报名截止</div><div class="v"><fmt:formatDate value="${activity.regDeadline}" pattern="yyyy-MM-dd HH:mm"/></div>
      <div class="k">活动说明</div><div class="v">${activity.content}</div>
    </div>
    <c:choose>
      <c:when test="${not empty msg}"><div class="msg ${msg == 'OK' ? 'ok' : 'err'}">${msg}</div></c:when>
      <c:otherwise>
        <c:if test="${not empty regStatus}">
          <p style="margin-top:16px">
            <span class="tag ${regStatus == 'SIGNED' ? 'info' : (regStatus == 'ABSENT' ? 'ended' : 'open')}">${regStatus == 'SIGNED' ? '已签到' : (regStatus == 'ABSENT' ? '已标记缺席' : '已报名')}</span>
            <c:if test="${regStatus == 'REGISTERED' && activity.regOpen == 1 && activity.status == 0}">
              <form method="post" action="${pageContext.request.contextPath}/student/register/${activity.id}" style="display:inline;margin-left:10px" onsubmit="return confirm('确定要取消报名吗？');">
                <input type="hidden" name="action" value="cancel">
                <button class="btn ghost" type="submit">取消报名</button>
              </form>
            </c:if>
          </p>
        </c:if>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && empty regStatus && activity.regOpen == 1 && activity.status == 0}">
          <form method="post" action="${pageContext.request.contextPath}/student/register/${activity.id}" style="margin-top:18px">
            <button class="btn btn-lg" type="submit">🚀 立即报名</button>
          </form>
        </c:if>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && activity.status == 1 && (empty regStatus || regStatus == 'REGISTERED')}">
          <p style="margin-top:16px"><a class="btn btn-lg ok" href="${pageContext.request.contextPath}/student/signIn?activityId=${activity.id}">📷 前往现场签到</a></p>
        </c:if>
        <c:if test="${loggedIn && sessionScope.user.role == 'student' && (activity.regOpen == 0 || activity.status != 0) && activity.status != 1}">
          <p class="muted" style="margin-top:16px">${activity.status == 4 ? '该活动已被社团管理员终止，无法报名。' : '该活动当前不可报名（名额已满或已结束）'}</p>
        </c:if>
      </c:otherwise>
    </c:choose>
    <p style="margin-top:18px"><a class="btn ghost" href="${pageContext.request.contextPath}/activities">← 返回活动大厅</a></p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
