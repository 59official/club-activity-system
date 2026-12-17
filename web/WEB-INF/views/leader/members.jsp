<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>社团成员 · 社团活动报名与签到管理系统</title>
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
    <c:choose>
      <c:when test="${not empty err}">
        <h2>社团成员</h2>
        <div class="msg err">${err}</div>
      </c:when>
      <c:otherwise>
        <h2>社团成员 · ${club.name}</h2>
        <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
        <p class="muted">共 <b style="color:var(--brand)">${empty list ? 0 : list.size()}</b> 位社员 ·
          有 <a href="${pageContext.request.contextPath}/leader/clubApplies"><b>${pendingCount}</b> 条入团申请待审核</a>
        </p>
        <c:if test="${empty list}">
          <div class="empty"><div class="big">👥</div>还没有学生加入本社团</div>
        </c:if>
        <div style="overflow-x:auto">
        <table>
          <thead><tr><th>#</th><th>账号</th><th>姓名</th><th>加入时间</th><th>操作</th></tr></thead>
          <tbody>
          <c:forEach var="m" items="${list}" varStatus="s">
            <tr>
              <td>${s.count}</td>
              <td>${m.username}</td>
              <td>${m.realName}</td>
              <td><fmt:formatDate value="${m.joinedAt}" pattern="yyyy-MM-dd HH:mm"/></td>
              <td>
                <form method="post" action="${pageContext.request.contextPath}/leader/members" style="display:inline"
                      onsubmit="return confirm('确定把「${m.realName}」移出社团吗？')">
                  <input type="hidden" name="action" value="remove">
                  <input type="hidden" name="userId" value="${m.userId}">
                  <button class="btn ghost" type="submit">移出社团</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          </tbody>
        </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
