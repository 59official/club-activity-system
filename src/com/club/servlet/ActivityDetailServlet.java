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
        req.setAttribute("activity", a);
        req.setAttribute("loggedIn", session != null && session.getAttribute("user") != null);
        if (session != null && session.getAttribute("user") != null) {
            User u = (User) session.getAttribute("user");
            if ("student".equals(u.getRole())) {
                Registration r = new RegistrationDao().find(id, u.getId());
                if (r != null) req.setAttribute("regStatus", r.getStatus());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/activity/detail.jsp").forward(req, resp);
    }
}
