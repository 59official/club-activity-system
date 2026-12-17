package com.club.servlet;

import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ArchiveServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        com.club.entity.User user = (com.club.entity.User)
                req.getSession().getAttribute("user");
        String msg = new ActivityService().archive(activityId, user.getId());
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/leader/archiveResult.jsp").forward(req, resp);
    }
}
