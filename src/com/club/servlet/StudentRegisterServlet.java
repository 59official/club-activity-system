package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** 学生自助注册账号（/register，公开访问）。 */
public class StudentRegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            resp.sendRedirect(req.getContextPath() + "/activities");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String realName = trim(req.getParameter("realName"));
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");
        if (password == null) password = "";
        if (confirm == null) confirm = "";

        Map<String, String> errors = new LinkedHashMap<>();
        if (username.isEmpty()) {
            errors.put("username", "请填写用户名");
        } else if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            errors.put("username", "用户名须为 3–20 位的字母、数字或下划线");
        } else if (new UserDao().findByUsername(username) != null) {
            errors.put("username", "用户名「" + username + "」已被占用，换一个试试");
        }

        if (realName.isEmpty()) {
            errors.put("realName", "请填写真实姓名");
        } else if (realName.length() < 2 || realName.length() > 20) {
            errors.put("realName", "姓名须为 2–20 个字");
        }

        if (password.isEmpty()) errors.put("password", "请填写密码");
        else if (password.length() < 6) errors.put("password", "密码至少 6 位");
        else if (password.length() > 32) errors.put("password", "密码最多 32 位");

        if (confirm.isEmpty()) errors.put("confirm", "请再次输入密码确认");
        else if (!password.isEmpty() && !confirm.equals(password)) {
            errors.put("confirm", "两次输入的密码不一致");
        }

        if (!errors.isEmpty()) {
            Map<String, String> form = new LinkedHashMap<>();
            form.put("username", username);
            form.put("realName", realName);
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        User u = new User();
        u.setUsername(username);
        u.setRealName(realName);
        u.setRole("student");
        u.setEnabled(1);
        try {
            new UserService().createUser(u, password);
        } catch (Exception e) {
            errors.put("username", "注册失败：该用户名可能已被占用，请换一个再试");
            Map<String, String> form = new LinkedHashMap<>();
            form.put("username", username);
            form.put("realName", realName);
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/login?reg=1");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
