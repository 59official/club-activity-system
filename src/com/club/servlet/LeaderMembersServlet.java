package com.club.servlet;

import com.club.entity.Club;
import com.club.entity.ClubMember;
import com.club.entity.User;
import com.club.service.ClubMemberService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/** 负责人：查看本社团成员名单 / 把成员移出社团。 */
public class LeaderMembersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        ClubMemberService service = new ClubMemberService();
        Club club = service.clubOfLeader(user.getId());
        if (club == null) {
            req.setAttribute("err", "当前账号还没有关联的社团");
        } else {
            List<ClubMember> list = service.members(club.getId());
            req.setAttribute("club", club);
            req.setAttribute("list", list);
            req.setAttribute("pendingCount", service.pendingCount(club.getId()));
        }
        req.getRequestDispatcher("/WEB-INF/views/leader/members.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String msg;
        try {
            if ("remove".equals(req.getParameter("action"))) {
                int memberUserId = Integer.parseInt(req.getParameter("userId"));
                msg = new ClubMemberService().removeMember(user.getId(), memberUserId);
            } else {
                msg = "未知操作";
            }
        } catch (Exception e) {
            msg = "操作失败：" + e.getMessage();
        }
        resp.sendRedirect(req.getContextPath() + "/leader/members?msg=" + URLEncoder.encode(msg, "UTF-8"));
    }
}
