package com.club.servlet;

import com.club.entity.User;
import com.club.service.ClubMemberService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/** 学生：提交入团申请 / 撤回申请（POST）。 */
public class ClubApplyServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        ClubMemberService service = new ClubMemberService();
        String action = req.getParameter("action");
        String msg;
        try {
            int clubId = Integer.parseInt(req.getParameter("clubId"));
            if ("withdraw".equals(action)) {
                msg = service.withdraw(clubId, user.getId());
            } else {
                msg = service.apply(clubId, user.getId(), req.getParameter("reason"));
            }
        } catch (Exception e) {
            msg = "操作失败：" + e.getMessage();
        }
        resp.sendRedirect(req.getContextPath() + "/student/clubs?msg=" + URLEncoder.encode(msg, "UTF-8"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/student/clubs");
    }
}
