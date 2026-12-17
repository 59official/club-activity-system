<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>我的社团 · 社团活动报名与签到管理系统</title>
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
    <h2>我加入的社团</h2>
    <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
    <c:if test="${empty clubs}">
      <div class="empty"><div class="big">🏛️</div>你还没有加入任何社团<br>
        <a class="btn" href="${pageContext.request.contextPath}/student/clubs">去社团广场看看</a></div>
    </c:if>
    <c:if test="${not empty clubs}">
      <div style="overflow-x:auto">
      <table>
        <thead><tr><th>社团</th><th>负责人</th><th>简介</th><th>成员数</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach var="c" items="${clubs}">
          <tr>
            <td><b>${c.name}</b></td>
            <td>${empty c.leaderName ? '—' : c.leaderName}</td>
            <td>${empty c.description ? '暂无简介' : c.description}</td>
            <td>${c.memberCount} 人</td>
            <td>
              <form method="post" action="${pageContext.request.contextPath}/student/club/quit" style="display:inline"
                    onsubmit="return confirm('确定要退出「${c.name}」吗？')">
                <input type="hidden" name="clubId" value="${c.id}">
                <button class="btn ghost" type="submit">退出社团</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
      </div>
    </c:if>
  </div>

  <div class="card">
    <h2>我的入团申请</h2>
    <c:if test="${empty applies}">
      <div class="empty"><div class="big">📮</div>你还没有提交过入团申请<br>
        <a class="btn" href="${pageContext.request.contextPath}/student/clubs">去申请加入社团</a></div>
    </c:if>
    <c:if test="${not empty applies}">
      <div style="overflow-x:auto">
      <table>
        <thead><tr><th>社团</th><th>申请理由</th><th>申请时间</th><th>状态</th><th>审核信息</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach var="a" items="${applies}">
          <tr>
            <td><b>${a.clubName}</b></td>
            <td>${empty a.reason ? '（未填写）' : a.reason}</td>
            <td><fmt:formatDate value="${a.applyTime}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td>
              <c:choose>
                <c:when test="${a.status == 'PENDING'}"><span class="tag full">待审核</span></c:when>
                <c:when test="${a.status == 'APPROVED'}"><span class="tag open">已通过</span></c:when>
                <c:otherwise><span class="tag ended">已驳回</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <c:if test="${not empty a.auditTime}"><fmt:formatDate value="${a.auditTime}" pattern="yyyy-MM-dd HH:mm"/><br></c:if>
              <c:if test="${not empty a.auditRemark}">理由：<c:out value="${a.auditRemark}"/></c:if>
            </td>
            <td>
              <c:if test="${a.status == 'PENDING'}">
                <form method="post" action="${pageContext.request.contextPath}/student/club/apply" style="display:inline">
                  <input type="hidden" name="clubId" value="${a.clubId}">
                  <input type="hidden" name="action" value="withdraw">
                  <button class="btn ghost" type="submit">撤回</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
      </div>
    </c:if>
    <p class="field-hint">提示：如果申请被驳回，可以到「社团广场」重新提交申请；申请被负责人驳回后可以再次申请。</p>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
