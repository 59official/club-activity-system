package com.club.servlet;

import com.club.entity.User;
import com.club.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/** 个人中心：查看账号信息 + 修改密码。 */
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String oldPassword = req.getParameter("oldPassword");
        String newPassword = req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword");
        String r = new UserService().changePassword(user.getId(), oldPassword, newPassword, confirm);
        if ("OK".equals(r)) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/login?msg="
                    + URLEncoder.encode("密码修改成功，请用新密码重新登录", "UTF-8"));
            return;
        }
        req.setAttribute("err", r);
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }
}
