package com.club.servlet;

import com.club.entity.Club;
import com.club.entity.ClubApply;
import com.club.entity.User;
import com.club.service.ClubMemberService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** 学生：我的社团（已加入的社团 + 我的入团申请记录）。 */
public class StudentMyClubsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        ClubMemberService service = new ClubMemberService();
        List<Club> all = service.search(user.getId(), null);
        List<Club> joined = new ArrayList<Club>();
        for (Club c : all) {
            if (c.getJoined() != null && c.getJoined() > 0) {
                joined.add(c);
            }
        }
        List<ClubApply> applies = service.listByUser(user.getId());
        req.setAttribute("clubs", joined);
        req.setAttribute("applies", applies);
        req.getRequestDispatcher("/WEB-INF/views/student/myClubs.jsp").forward(req, resp);
    }
}
