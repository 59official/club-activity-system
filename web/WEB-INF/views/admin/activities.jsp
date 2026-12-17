<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>活动申请审核 · 社团活动报名与签到管理系统</title>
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
    <h2>待审核的活动申请 <span class="tag info">${pendingCount} 条</span></h2>
    <c:if test="${not empty param.msg}"><div class="msg"><c:out value="${param.msg}"/></div></c:if>
    <div class="field-hint" style="margin-top:0">社团负责人提交活动申请后，需要在这里审核通过，活动才会出现在活动大厅并接受报名。</div>

    <c:if test="${pendingCount == 0}">
      <div class="empty">暂无待审核的活动申请</div>
    </c:if>

    <c:if test="${pendingCount > 0}">
    <table>
      <thead>
      <tr>
        <th style="width:30%">活动申请</th>
        <th style="width:16%">主办社团 / 申请人</th>
        <th style="width:24%">时间 · 地点 · 名额</th>
        <th>审核</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <c:if test="${a.auditStatus == 'PENDING'}">
        <tr>
          <td>
            <div style="font-weight:700;font-size:14.5px">${a.title}</div>
            <div class="muted" style="font-size:12.5px;margin-top:4px">提交于 <fmt:formatDate value="${a.applyTime}" pattern="yyyy-MM-dd HH:mm"/></div>
            <div style="margin-top:8px;font-size:13px;line-height:1.7"><c:out value="${a.content}"/></div>
            <div style="margin-top:8px"><a href="${pageContext.request.contextPath}/activity/${a.id}">查看详情</a></div>
          </td>
          <td>
            <div style="font-weight:600">${a.clubName}</div>
            <div class="muted" style="font-size:12.5px;margin-top:4px">申请人：<c:out value="${a.leaderName}"/></div>
          </td>
          <td style="font-size:13px;line-height:1.8">
            <div><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></div>
            <div><c:out value="${a.location}"/></div>
            <div>名额 ${a.quota} 人</div>
            <div class="muted">报名截止 <fmt:formatDate value="${a.regDeadline}" pattern="yyyy-MM-dd HH:mm"/></div>
          </td>
          <td>
            <form method="post" action="${pageContext.request.contextPath}/admin/activities" style="display:inline"
                  onsubmit="return confirm('确认通过该活动申请？通过后活动将出现在活动大厅。')">
              <input type="hidden" name="action" value="approve">
              <input type="hidden" name="id" value="${a.id}">
              <button class="btn ok" type="submit">通过</button>
            </form>
            <form method="post" action="${pageContext.request.contextPath}/admin/activities" style="margin-top:10px">
              <input type="hidden" name="action" value="reject">
              <input type="hidden" name="id" value="${a.id}">
              <input type="text" name="remark" maxlength="255" placeholder="驳回理由（选填，默认：未通过社团管理员审核）">
              <button class="btn danger" type="submit" style="margin-top:6px">驳回</button>
            </form>
          </td>
        </tr>
        </c:if>
      </c:forEach>
      </tbody>
    </table>
    </c:if>
  </div>

  <div class="card">
    <h2>已审核记录</h2>
    <c:if test="${list.size() == pendingCount}"><div class="empty">暂无审核记录</div></c:if>
    <c:if test="${list.size() != pendingCount}">
    <table>
      <thead>
      <tr>
        <th>活动</th>
        <th>主办社团</th>
        <th>活动时间</th>
        <th>审核结果</th>
        <th>审核意见</th>
        <th>审核时间</th>
        <th>操作</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach var="a" items="${list}">
        <c:if test="${a.auditStatus != 'PENDING'}">
        <tr>
          <td>${a.title}</td>
          <td>${a.clubName}</td>
          <td><fmt:formatDate value="${a.activityTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td>
            <c:choose>
              <c:when test="${a.auditStatus == 'APPROVED'}"><span class="tag open">已通过</span></c:when>
              <c:otherwise><span class="tag ended">已驳回</span></c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:choose>
              <c:when test="${not empty a.auditRemark}"><c:out value="${a.auditRemark}"/></c:when>
              <c:otherwise>—</c:otherwise>
            </c:choose>
          </td>
          <td><fmt:formatDate value="${a.auditTime}" pattern="yyyy-MM-dd HH:mm"/></td>
          <td><a href="${pageContext.request.contextPath}/activity/${a.id}">查看</a></td>
        </tr>
        </c:if>
      </c:forEach>
      </tbody>
    </table>
    </c:if>
  </div>
</div>

<div class="footer">社团活动报名与签到管理系统 · Java Web 课程期末作品 · ${pageContext.request.contextPath}</div>
</body>
</html>
