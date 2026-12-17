package com.club.servlet;

import com.club.entity.Club;
import com.club.service.ClubService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员：社团管理（创建社团、审核发布权限）。 */
public class AdminClubsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Club> clubs = new ClubService().findAll();
        req.setAttribute("clubs", clubs);
        req.getRequestDispatcher("/WEB-INF/views/admin/clubs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        ClubService service = new ClubService();
        String msg;
        if ("create".equals(action)) {
            Club c = new Club();
            c.setName(req.getParameter("name"));
            c.setDescription(req.getParameter("description"));
            c.setPublishPermission(0);
            msg = service.createWithLeader(c, req.getParameter("leaderUsername"),
                    req.getParameter("leaderPassword"), req.getParameter("leaderRealName"));
        } else if ("approve".equals(action)) {
            msg = service.approve(Integer.parseInt(req.getParameter("id"))) > 0
                    ? "已通过发布权限审核" : "操作失败";
        } else if ("reject".equals(action)) {
            msg = service.reject(Integer.parseInt(req.getParameter("id"))) > 0
                    ? "已驳回发布权限" : "操作失败";
        } else {
            msg = "未知操作";
        }
        req.setAttribute("msg", msg);
        doGet(req, resp);
    }
}
