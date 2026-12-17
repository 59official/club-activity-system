<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>社团管理 · 社团活动报名与签到管理系统</title>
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
    <h2>社团管理</h2>
    <c:if test="${not empty param.msg or not empty msg}"><div class="msg"><c:out value="${not empty param.msg ? param.msg : msg}"/></div></c:if>
    <p class="muted">每个社团都有自己独立的「社团账号」（负责人登录名），负责人用它登录后可以发布活动、审核入团申请、管理社员。</p>
    <div style="overflow-x:auto">
    <table>
      <thead><tr><th>社团</th><th>社团账号</th><th>负责人</th><th>账号状态</th><th>操作</th></tr></thead>
      <tbody>
      <c:forEach var="c" items="${clubs}">
        <tr>
          <td><b>${c.name}</b><br><span class="muted" style="font-size:12.5px">${empty c.description ? '暂无简介' : c.description}</span></td>
          <td>${empty c.leaderUsername ? '—' : c.leaderUsername}</td>
          <td>${empty c.leaderRealName ? '—' : c.leaderRealName}</td>
          <td>
            <c:choose>
              <c:when test="${c.leaderEnabled == 1}"><span class="tag open">启用</span></c:when>
              <c:when test="${empty c.leaderEnabled}"><span class="tag muted">无账号</span></c:when>
              <c:otherwise><span class="tag ended">停用</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:if test="${not empty c.leaderId}">
              <form method="post" action="${pageContext.request.contextPath}/admin/clubs" style="display:inline"
                    onsubmit="return confirm('确定把「${c.name}」的社团账号密码重置为 123456 吗？')">
                <input type="hidden" name="action" value="reset">
                <input type="hidden" name="id" value="${c.id}">
                <button class="btn ghost" type="submit">重置密码</button>
              </form>
              <form method="post" action="${pageContext.request.contextPath}/admin/clubs" style="display:inline">
                <input type="hidden" name="action" value="toggle">
                <input type="hidden" name="id" value="${c.id}">
                <button class="btn ${c.leaderEnabled == 1 ? 'danger' : 'ok'}" type="submit">${c.leaderEnabled == 1 ? '停用账号' : '启用账号'}</button>
              </form>
            </c:if>
            <form method="post" action="${pageContext.request.contextPath}/admin/clubs" style="display:inline"
                  onsubmit="return confirm('确定删除社团「${c.name}」吗？该社团的活动、报名、签到记录和社团账号会一起删除，不能恢复。')">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${c.id}">
              <button class="btn danger" type="submit">删除社团</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    </div>
  </div>

  <div class="card">
    <h2>创建社团（同时创建社团账号）</h2>
    <c:if test="${not empty errors['_form']}"><div class="msg err"><c:out value="${errors['_form']}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/admin/clubs" novalidate>
      <input type="hidden" name="action" value="create">
      <label for="cn">社团名称 <span class="req">*</span></label>
      <input type="text" id="cn" name="name" placeholder="不超过 30 个字" value="<c:out value='${form.name}'/>" class="${not empty errors['_form'] ? 'invalid' : ''}">
      <label for="cd">社团简介</label>
      <textarea id="cd" name="description" rows="2" placeholder="不超过 200 个字"><c:out value="${form.description}"/></textarea>
      <label for="cu">社团账号（负责人登录名）<span class="req">*</span></label>
      <input type="text" id="cu" name="leaderUsername" placeholder="3–20 位字母、数字或下划线" value="<c:out value='${form.leaderUsername}'/>">
      <label for="cp">初始密码 <span class="req">*</span></label>
      <input type="text" id="cp" name="leaderPassword" placeholder="6–32 位，创建后记得告诉负责人">
      <label for="cr">负责人姓名 <span class="req">*</span></label>
      <input type="text" id="cr" name="leaderRealName" placeholder="2–20 个字" value="<c:out value='${form.leaderRealName}'/>">
      <button class="btn" type="submit" style="margin-top:14px">创建社团</button>
    </form>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
