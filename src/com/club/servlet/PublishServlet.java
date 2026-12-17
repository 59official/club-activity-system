package com.club.servlet;

import com.club.entity.Activity;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/** 负责人发布活动。 */
public class PublishServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Activity a = new Activity();
        a.setTitle(req.getParameter("title"));
        a.setContent(req.getParameter("content"));
        a.setLocation(req.getParameter("location"));
        a.setQuota(Integer.parseInt(req.getParameter("quota")));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        try {
            a.setActivityTime(new Timestamp(sdf.parse(req.getParameter("activityTime")).getTime()));
            a.setRegDeadline(new Timestamp(sdf.parse(req.getParameter("regDeadline")).getTime()));
        } catch (Exception e) {
            req.setAttribute("msg", "时间格式错误");
            req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
            return;
        }
        com.club.entity.User user = (com.club.entity.User) req.getSession().getAttribute("user");
        String msg = new ActivityService().publish(a, user.getId());
        if (!"OK".equals(msg)) {
            req.setAttribute("msg", msg);
            req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/leader/activities");
    }
}
