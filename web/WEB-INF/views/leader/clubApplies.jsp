<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>入团申请 · 社团活动报名与签到管理系统</title>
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
    <h2>入团申请<c:if test="${not empty club}"> · ${club.name}</c:if></h2>
    <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
    <c:if test="${not empty err}"><div class="msg err"><c:out value="${err}"/></div></c:if>

    <c:if test="${not empty club}">
      <p class="muted">有 <b>${pendingCount}</b> 条待审核的入团申请。通过后该同学就成为「${club.name}」的正式社员；驳回时可以填上理由，同学能在「我的社团」里看到。</p>
      <c:if test="${empty applies}">
        <div class="empty"><div class="big">📮</div>暂时没有同学提交入团申请</div>
      </c:if>
      <c:if test="${not empty applies}">
        <div style="overflow-x:auto">
        <table>
          <thead><tr><th>申请人</th><th>申请理由</th><th>申请时间</th><th>状态</th><th>审核操作</th></tr></thead>
          <tbody>
          <c:forEach var="a" items="${applies}">
            <tr>
              <td><b>${a.realName}</b><br><span class="muted">${a.username}</span></td>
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
                <c:choose>
                  <c:when test="${a.status == 'PENDING'}">
                    <form method="post" action="${pageContext.request.contextPath}/leader/clubApplies" style="display:inline">
                      <input type="hidden" name="id" value="${a.id}">
                      <input type="hidden" name="action" value="approve">
                      <button class="btn" type="submit">通过</button>
                    </form>
                    <form method="post" action="${pageContext.request.contextPath}/leader/clubApplies" style="display:inline;margin-left:6px">
                      <input type="hidden" name="id" value="${a.id}">
                      <input type="hidden" name="action" value="reject">
                      <input type="text" name="remark" maxlength="200" placeholder="驳回理由（选填）" style="width:150px;display:inline-block;margin:0 4px 0 0;padding:6px 8px">
                      <button class="btn ghost" type="submit">驳回</button>
                    </form>
                  </c:when>
                  <c:otherwise>
                    <span class="muted"><c:if test="${not empty a.auditTime}"><fmt:formatDate value="${a.auditTime}" pattern="yyyy-MM-dd HH:mm"/></c:if></span>
                    <c:if test="${not empty a.auditRemark}"><br><span class="muted">理由：<c:out value="${a.auditRemark}"/></span></c:if>
                  </c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
          </tbody>
        </table>
        </div>
      </c:if>
    </c:if>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
