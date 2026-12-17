package com.club.servlet;

import com.club.dao.AnnouncementDao;
import com.club.entity.Announcement;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

/** 管理员：发布 / 删除系统公告。 */
public class AdminAnnouncementsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("list", new AnnouncementDao().findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/announcements.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        AnnouncementDao dao = new AnnouncementDao();
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean ok = dao.delete(id) > 0;
            resp.sendRedirect(req.getContextPath() + "/admin/announcements?msg="
                    + URLEncoder.encode(ok ? "公告已删除" : "删除失败：公告不存在", "UTF-8"));
            return;
        }
        String title = req.getParameter("title") == null ? "" : req.getParameter("title").trim();
        String content = req.getParameter("content") == null ? "" : req.getParameter("content").trim();
        Map<String, String> errors = new LinkedHashMap<String, String>();
        if (title.isEmpty()) errors.put("title", "请填写公告标题");
        else if (title.length() > 100) errors.put("title", "标题不能超过 100 个字");
        if (content.isEmpty()) errors.put("content", "请填写公告内容");
        else if (content.length() > 1000) errors.put("content", "内容不能超过 1000 个字");
        if (!errors.isEmpty()) {
            Map<String, String> form = new LinkedHashMap<String, String>();
            form.put("title", title);
            form.put("content", content);
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            doGet(req, resp);
            return;
        }
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        User admin = (User) req.getSession().getAttribute("user");
        a.setAdminId(admin == null ? null : admin.getId());
        dao.insert(a);
        resp.sendRedirect(req.getContextPath() + "/admin/announcements?msg="
                + URLEncoder.encode("公告已发布", "UTF-8"));
    }
}
