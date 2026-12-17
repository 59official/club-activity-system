package com.club.servlet;

import com.club.entity.Club;
import com.club.service.ClubService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 管理员：社团管理（创建社团+社团账号 / 重置密码 / 启停账号 / 删除社团）。 */
public class AdminClubsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Club> clubs = new ClubService().findAllWithLeader();
        req.setAttribute("clubs", clubs);
        req.getRequestDispatcher("/WEB-INF/views/admin/clubs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        ClubService service = new ClubService();
        if ("create".equals(action)) {
            create(req, resp, service);
            return;
        }
        String msg;
        try {
            if ("reset".equals(action)) {
                msg = service.resetLeaderPassword(Integer.parseInt(req.getParameter("id")));
            } else if ("toggle".equals(action)) {
                msg = service.toggleLeaderEnabled(Integer.parseInt(req.getParameter("id")));
            } else if ("delete".equals(action)) {
                msg = service.deleteClub(Integer.parseInt(req.getParameter("id")));
            } else if ("approve".equals(action)) {
                msg = service.approve(Integer.parseInt(req.getParameter("id"))) > 0 ? "已通过发布权限审核" : "操作失败";
            } else if ("reject".equals(action)) {
                msg = service.reject(Integer.parseInt(req.getParameter("id"))) > 0 ? "已驳回发布权限" : "操作失败";
            } else {
                msg = "未知操作";
            }
        } catch (Exception e) {
            msg = "操作失败：" + e.getMessage();
        }
        req.setAttribute("msg", msg);
        doGet(req, resp);
    }

    private void create(HttpServletRequest req, HttpServletResponse resp, ClubService service)
            throws ServletException, IOException {
        String name = trim(req.getParameter("name"));
        String description = trim(req.getParameter("description"));
        String leaderUsername = trim(req.getParameter("leaderUsername"));
        String leaderPassword = req.getParameter("leaderPassword");
        if (leaderPassword == null) leaderPassword = "";
        String leaderRealName = trim(req.getParameter("leaderRealName"));

        Club c = new Club();
        c.setName(name);
        c.setDescription(description);
        String r = service.createWithLeader(c, leaderUsername, leaderPassword, leaderRealName);
        if ("OK".equals(r)) {
            resp.sendRedirect(req.getContextPath() + "/admin/clubs?msg="
                    + URLEncoder.encode("已创建社团「" + name + "」及其社团账号 " + leaderUsername, "UTF-8"));
            return;
        }
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put("_form", r);
        Map<String, String> form = new LinkedHashMap<>();
        form.put("name", name);
        form.put("description", description);
        form.put("leaderUsername", leaderUsername);
        form.put("leaderRealName", leaderRealName);
        req.setAttribute("form", form);
        req.setAttribute("errors", errors);
        doGet(req, resp);
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
