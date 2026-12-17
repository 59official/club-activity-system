package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员：账号管理（启用/禁用学生账号）。 */
public class AdminUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<User> users = new UserDao().findStudents();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String msg = new UserService().toggleEnabled(id) > 0
                ? "账号状态已切换" : "操作失败";
        req.setAttribute("msg", msg);
        doGet(req, resp);
    }
}
