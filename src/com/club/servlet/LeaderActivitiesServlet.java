package com.club.servlet;

import com.club.entity.User;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class LeaderActivitiesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        List list = new ActivityService().findByLeader(user.getId(), user.getClubId());
        req.setAttribute("list", list);
        req.getRequestDispatcher("/WEB-INF/views/leader/activities.jsp").forward(req, resp);
    }
}
