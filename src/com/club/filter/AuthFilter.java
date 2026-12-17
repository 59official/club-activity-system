package com.club.filter;

import com.club.entity.User;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 角色鉴权过滤器：
 *  /admin/*  仅管理员可访问
 *  /leader/* 仅社团负责人可访问
 *  /student/* 仅学生可访问
 *  其他路径公开访问。
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI();
        String ctx = req.getContextPath();
        String rel = path.startsWith(ctx) ? path.substring(ctx.length()) : path;

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (rel.startsWith("/admin/") && !isRole(user, "admin")) block(req, resp, "仅管理员可访问");
        else if (rel.startsWith("/leader/") && !isRole(user, "leader")) block(req, resp, "仅社团负责人可访问");
        else if (rel.startsWith("/student/") && !isRole(user, "student")) block(req, resp, "仅学生可访问");
        else chain.doFilter(request, response);
    }

    private boolean isRole(User user, String role) {
        return user != null && role.equals(user.getRole());
    }

    private void block(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws IOException {
        // Location 头必须是 ASCII：中文提示先做 URL 编码，页面再按 param.msg 解码显示
        resp.sendRedirect(req.getContextPath() + "/login?msg="
                + URLEncoder.encode(msg, "UTF-8"));
    }

    @Override
    public void destroy() { }
}
