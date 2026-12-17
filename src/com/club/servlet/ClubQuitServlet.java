package com.club.servlet;

import com.club.entity.User;
import com.club.service.ClubMemberService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/** 学生：退出社团（POST）。 */
public class ClubQuitServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String msg;
        try {
            int clubId = Integer.parseInt(req.getParameter("clubId"));
            msg = new ClubMemberService().quit(clubId, user.getId());
        } catch (NumberFormatException e) {
            msg = "参数错误：社团编号无效";
        }
        resp.sendRedirect(req.getContextPath() + "/student/clubs?msg="
                + URLEncoder.encode(msg, "UTF-8"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/student/clubs");
    }
}
