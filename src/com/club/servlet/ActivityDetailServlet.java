package com.club.servlet;

import com.club.dao.RegistrationDao;
import com.club.entity.Activity;
import com.club.entity.Registration;
import com.club.entity.User;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class ActivityDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id = Integer.parseInt(req.getPathInfo().substring(1));
        Activity a = new ActivityService().findById(id);
        if (a == null) {
            resp.sendRedirect(req.getContextPath() + "/activities");
            return;
        }
        HttpSession session = req.getSession(false);
        User current = session != null && session.getAttribute("user") != null
                ? (User) session.getAttribute("user") : null;
        boolean isAdmin = current != null && "admin".equals(current.getRole());
        // 未通过审核的活动申请只有管理员可以查看（用于审核预览），其他人一律回活动大厅
        if (!"APPROVED".equals(a.getAuditStatus()) && !isAdmin) {
            resp.sendRedirect(req.getContextPath() + "/activities");
            return;
        }
        req.setAttribute("activity", a);
        req.setAttribute("loggedIn", session != null && session.getAttribute("user") != null);
        if (current != null && "student".equals(current.getRole())) {
            Registration r = new RegistrationDao().find(id, current.getId());
            if (r != null) req.setAttribute("regStatus", r.getStatus());
        }
        req.getRequestDispatcher("/WEB-INF/views/activity/detail.jsp").forward(req, resp);
    }
}
