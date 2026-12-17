package com.club.servlet;

import com.club.entity.Activity;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/** 社团管理员：查看正在进行的活动，并可在需要时终止活动。 */
public class AdminOngoingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ActivityService service = new ActivityService();
        List<Activity> list = service.findOngoing();
        req.setAttribute("list", list);
        req.getRequestDispatcher("/WEB-INF/views/admin/ongoing.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        String msg;
        if (!"terminate".equals(action)) {
            msg = "未知操作";
        } else if (idStr == null || !idStr.matches("\\d+")) {
            msg = "活动编号不正确";
        } else {
            ActivityService service = new ActivityService();
            Activity a = service.findById(Integer.parseInt(idStr));
            if (a == null) {
                msg = "活动不存在";
            } else {
                String r = service.terminate(a.getId());
                if ("OK".equals(r)) {
                    msg = "已终止活动「" + a.getTitle() + "」，该活动已从活动大厅下架，不能继续报名或签到";
                } else {
                    msg = r;
                }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/ongoing?msg="
                + URLEncoder.encode(msg, "UTF-8"));
    }
}
