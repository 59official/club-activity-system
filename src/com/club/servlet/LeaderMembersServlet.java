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
import java.util.List;

/** 负责人：查看本社团的成员名单。 */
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
        }
        req.getRequestDispatcher("/WEB-INF/views/leader/members.jsp").forward(req, resp);
    }
}
