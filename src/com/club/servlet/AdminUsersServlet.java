package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 管理员：学生账号管理（新增 / 启用禁用 / 重置密码 / 删除 / 搜索）。 */
public class AdminUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q");
        if (q == null) q = "";
        q = q.trim();
        List<User> users = new UserDao().searchStudents(q);
        req.setAttribute("users", users);
        req.setAttribute("q", q);
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("create".equals(action)) {
            create(req, resp);
            return;
        }
        if ("reset".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean ok = new UserService().resetPassword(id);
            String msg = ok ? "密码已重置为 123456，请提醒学生尽快登录修改密码" : "重置失败：账号不存在";
            back(req, resp, msg);
            return;
        }
        if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String r = new UserService().deleteStudent(id);
            back(req, resp, "OK".equals(r) ? "学生账号已删除" : r);
            return;
        }
        int id = Integer.parseInt(req.getParameter("id"));
        String msg = new UserService().toggleEnabled(id) > 0 ? "账号状态已切换" : "操作失败";
        back(req, resp, msg);
    }

    private void back(HttpServletRequest req, HttpServletResponse resp, String msg)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/admin/users?msg=" + URLEncoder.encode(msg, "UTF-8"));
    }

    private void create(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String realName = trim(req.getParameter("realName"));
        String password = req.getParameter("password");
        if (password == null) password = "";

        Map<String, String> errors = new LinkedHashMap<>();
        if (username.isEmpty()) {
            errors.put("username", "请填写登录名");
        } else if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            errors.put("username", "登录名须为 3–20 位的字母、数字或下划线");
        } else if (new UserDao().findByUsername(username) != null) {
            errors.put("username", "登录名「" + username + "」已存在，换一个试试");
        }
        if (realName.isEmpty()) errors.put("realName", "请填写姓名");
        else if (realName.length() < 2 || realName.length() > 20) errors.put("realName", "姓名须为 2–20 个字");
        if (password.isEmpty()) errors.put("password", "请填写初始密码");
        else if (password.length() < 6) errors.put("password", "密码至少 6 位");

        if (!errors.isEmpty()) {
            Map<String, String> form = new LinkedHashMap<>();
            form.put("username", username);
            form.put("realName", realName);
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            doGet(req, resp);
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
            errors.put("username", "创建失败：登录名可能已被占用");
            Map<String, String> form = new LinkedHashMap<>();
            form.put("username", username);
            form.put("realName", realName);
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            doGet(req, resp);
            return;
        }
        back(req, resp, "已创建学生账号：" + username);
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
