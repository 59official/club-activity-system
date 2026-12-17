package com.club.servlet;

import com.club.dao.ActivityDao;
import com.club.dao.AnnouncementDao;
import com.club.dao.ClubDao;
import com.club.dao.ClubMemberDao;
import com.club.dao.RegistrationDao;
import com.club.dao.UserDao;
import com.club.entity.Activity;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员首页：统计数据。 */
public class AdminDashServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Activity> all = new ActivityDao().findPublic(null, null);
        int totalReg = 0;
        int signed = 0;
        for (Activity a : all) {
            List<Object[]> stats = new RegistrationDao().countByStatus(a.getId());
            for (Object[] row : stats) {
                String st = String.valueOf(row[0]);
                int n = ((Number) row[1]).intValue();
                totalReg += n;
                if ("SIGNED".equals(st)) signed += n;
            }
        }
        req.setAttribute("activityCount", all.size());
        req.setAttribute("regCount", totalReg);
        req.setAttribute("signedCount", signed);
        req.setAttribute("pendingCount", new ActivityDao().countByAuditStatus("PENDING"));
        req.setAttribute("ongoingCount", new ActivityDao().findOngoing().size());
        req.setAttribute("clubCount", new ClubDao().findAll().size());
        req.setAttribute("studentCount", new UserDao().countByRole("student"));
        req.setAttribute("pendingClubApplyCount", new ClubMemberDao().countPendingAll());
        req.setAttribute("announcementCount", new AnnouncementDao().count());
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
