package com.club.servlet;

import com.club.dao.AnnouncementDao;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 系统公告：所有登录用户可查看。 */
public class AnnouncementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("list", new AnnouncementDao().findAll());
        req.getRequestDispatcher("/WEB-INF/views/announcements.jsp").forward(req, resp);
    }
}
