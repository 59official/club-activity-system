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
    <h2>我发布的活动申请</h2>
    <c:if test="${param.ok == 'publish'}"><div class="msg">✅ 活动申请已提交，等待社团管理员审核。审核通过后会出现在活动大厅。</div></c:if>
    <p><a class="btn" href="${pageContext.request.contextPath}/leader/publish">＋ 申请发布活动</a></p>
    <c:if test="${empty list}"><div class="msg">还没有提交过活动申请</div></c:if>
    <table>
      <thead><tr><th>活动名称</th><th>时间</th><th>地点</th><th>名额</th><th>活动状态</th><th>审核状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <tr>
          <td>${a.title}</td>
          <td><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>${a.location}</td>
          <td>${a.registeredCount}/${a.quota}</td>
          <td>
            <c:choose>
              <c:when test="${a.regOpen == 1}"><span class="tag open">报名中</span></c:when>
              <c:when test="${a.status == 1}"><span class="tag open">进行中</span></c:when>
              <c:when test="${a.status == 3}"><span class="tag archived">已归档</span></c:when>
              <c:when test="${a.status == 4}"><span class="tag ended">已被管理员终止</span></c:when>
              <c:otherwise><span class="tag ended">已结束</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:choose>
              <c:when test="${a.auditStatus == 'PENDING'}"><span class="tag info">待审核</span></c:when>
              <c:when test="${a.auditStatus == 'APPROVED'}"><span class="tag open">已通过</span></c:when>
              <c:otherwise><span class="tag ended">已驳回</span></c:otherwise>
            </c:choose>
            <c:if test="${a.auditStatus == 'REJECTED' && not empty a.auditRemark}">
              <div class="muted" style="font-size:12px;margin-top:4px;max-width:200px">理由：<c:out value="${a.auditRemark}"/></div>
            </c:if>
          </td>
          <td>
            <c:if test="${a.auditStatus == 'APPROVED'}">
              <a href="${pageContext.request.contextPath}/leader/regList/${a.id}">报名名单</a>
              <c:if test="${a.status == 2 || a.status == 1}">
                <form method="post" action="${pageContext.request.contextPath}/leader/archive/${a.id}" style="display:inline">
                  <button class="btn" type="submit">结束并归档</button>
                </form>
              </c:if>
            </c:if>
            <c:if test="${a.auditStatus == 'PENDING'}"><span class="muted">等待管理员审核</span></c:if>
            <c:if test="${a.auditStatus == 'REJECTED'}"><span class="muted">未通过审核，不可报名</span></c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
