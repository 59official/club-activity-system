package com.club.servlet;

import com.club.entity.Club;
import com.club.entity.User;
import com.club.service.ClubMemberService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 学生：社团广场（浏览全部社团、加入 / 退出）。 */
public class StudentClubsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String keyword = req.getParameter("keyword");
        ClubMemberService service = new ClubMemberService();
        List<Club> clubs = service.search(user.getId(), keyword);
        req.setAttribute("clubs", clubs);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("total", clubs.size());
        req.getRequestDispatcher("/WEB-INF/views/student/clubs.jsp").forward(req, resp);
    }
}
