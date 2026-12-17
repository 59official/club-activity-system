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

/** 社团管理员：审核社团负责人提交的活动发布申请。 */
public class AdminActivitiesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ActivityService service = new ActivityService();
        List<Activity> list = service.findAllForAudit();
        req.setAttribute("list", list);
        req.setAttribute("pendingCount", service.countPending());
        req.getRequestDispatcher("/WEB-INF/views/admin/activities.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        String msg;
        if (!"approve".equals(action) && !"reject".equals(action)) {
            msg = "未知操作";
        } else if (idStr == null || !idStr.matches("\\d+")) {
            msg = "活动申请编号不正确";
        } else {
            ActivityService service = new ActivityService();
            Activity a = service.findById(Integer.parseInt(idStr));
            if (a == null) {
                msg = "活动不存在";
            } else {
                boolean approve = "approve".equals(action);
                String remark = req.getParameter("remark");
                if (approve) remark = "";
                String r = service.audit(a.getId(), approve, remark);
                if ("OK".equals(r)) {
                    msg = approve ? "已通过「" + a.getTitle() + "」的活动申请，活动已发布到活动大厅"
                                  : "已驳回「" + a.getTitle() + "」的活动申请";
                } else {
                    msg = r;
                }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/activities?msg="
                + URLEncoder.encode(msg, "UTF-8"));
    }
}
