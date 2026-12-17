<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>公告管理 · 社团活动报名与签到管理系统</title>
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
    <h2>公告管理</h2>
    <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
    <c:if test="${empty list}"><div class="empty"><div class="big">📢</div>还没有公告，先在下面发布第一条吧</div></c:if>
    <c:if test="${not empty list}">
      <div style="overflow-x:auto">
      <table>
        <thead><tr><th>标题</th><th>内容</th><th>发布人</th><th>发布时间</th><th>操作</th></tr></thead>
        <tbody>
        <c:forEach var="a" items="${list}">
          <tr>
            <td><b><c:out value="${a.title}"/></b></td>
            <td style="max-width:420px"><c:out value="${a.content}"/></td>
            <td>${empty a.adminName ? '管理员' : a.adminName}</td>
            <td><fmt:formatDate value="${a.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td>
              <form method="post" action="${pageContext.request.contextPath}/admin/announcements" style="display:inline"
                    onsubmit="return confirm('确定删除这条公告吗？')">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${a.id}">
                <button class="btn ghost" type="submit">删除</button>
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
    <h2>发布新公告</h2>
    <c:if test="${not empty errors['_form']}"><div class="msg err"><c:out value="${errors['_form']}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/admin/announcements" novalidate>
      <label for="at">公告标题 <span class="req">*</span></label>
      <input type="text" id="at" name="title" maxlength="100" placeholder="不超过 100 个字"
             value="<c:out value='${form.title}'/>" class="${not empty errors.title ? 'invalid' : ''}">
      <c:if test="${not empty errors.title}"><div class="err-msg">${errors.title}</div></c:if>

      <label for="ac">公告内容 <span class="req">*</span></label>
      <textarea id="ac" name="content" rows="4" maxlength="1000" placeholder="不超过 1000 个字"
                class="${not empty errors.content ? 'invalid' : ''}"><c:out value="${form.content}"/></textarea>
      <c:if test="${not empty errors.content}"><div class="err-msg">${errors.content}</div></c:if>

      <button class="btn" type="submit" style="margin-top:14px">发布公告</button>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
