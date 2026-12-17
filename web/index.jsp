<%@ page contentType="text/html;charset=UTF-8" %>
<%
    // 系统入口：已登录进入活动大厅，未登录跳到登录页
    String target = request.getContextPath();
    if (session.getAttribute("user") != null) {
        target += "/activities";
    } else {
        target += "/login";
    }
    response.sendRedirect(target);
%>
