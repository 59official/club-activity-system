package com.club.servlet;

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

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username") == null ? "" : req.getParameter("username").trim();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        Map<String, String> errors = new LinkedHashMap<>();
        if (username.isEmpty()) errors.put("username", "请填写用户名");
        if (password.isEmpty()) errors.put("password", "请填写密码");

        if (errors.isEmpty()) {
            User user = new UserService().login(username, password);
            if (user != null) {
                HttpSession session = req.getSession();
                session.setAttribute("user", user);
                String role = user.getRole();
                if ("admin".equals(role)) resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                else if ("leader".equals(role)) resp.sendRedirect(req.getContextPath() + "/leader/activities");
                else resp.sendRedirect(req.getContextPath() + "/activities");
                return;
            }
            errors.put("password", "用户名或密码不正确，请重新输入");
        }

        // 失败时 forward 回登录页：用户名保留在输入框里，对应字段标红
        req.setAttribute("username", username);
        req.setAttribute("errors", errors);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}
