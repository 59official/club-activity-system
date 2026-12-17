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
import java.net.URLEncoder;
import java.util.List;

/** 负责人：审核本社团的入团申请（通过 / 驳回）。 */
public class LeaderClubAppliesServlet extends HttpServlet {

    private final ClubMemberService service = new ClubMemberService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        Club club = service.clubOfLeader(user.getId());
        if (club == null) {
            req.setAttribute("err", "当前账号还没有关联的社团");
        } else {
            List<ClubApply> applies = service.listByClub(user.getId());
            req.setAttribute("club", club);
            req.setAttribute("applies", applies);
            req.setAttribute("pendingCount", service.pendingCount(club.getId()));
        }
        req.getRequestDispatcher("/WEB-INF/views/leader/clubApplies.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        String msg;
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if ("approve".equals(action)) {
                msg = service.approve(id);
            } else if ("reject".equals(action)) {
                msg = service.reject(id, req.getParameter("remark"));
            } else {
                msg = "未知操作";
            }
        } catch (Exception e) {
            msg = "操作失败：" + e.getMessage();
        }
        resp.sendRedirect(req.getContextPath() + "/leader/clubApplies?msg="
                + URLEncoder.encode(msg, "UTF-8"));
    }
}
