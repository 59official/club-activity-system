package com.club.servlet;

import com.club.entity.Activity;
import com.club.entity.Club;
import com.club.service.ActivityService;
import com.club.service.ClubService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 公开活动列表：社团筛选 + 关键词搜索 + 分页。 */
public class ActivityListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String clubId = req.getParameter("clubId");
        String keyword = req.getParameter("keyword");
        String pageStr = req.getParameter("page");
        int page = pageStr == null ? 1 : Integer.parseInt(pageStr);

        List<Activity> all = new ActivityService().findPublic(clubId, keyword);
        int total = all.size();
        int totalPages = (total + 5) / 6;
        if (totalPages < 1) totalPages = 1;
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int from = (page - 1) * 6;
        List<Activity> pageList = from + 6 > total
                ? all.subList(from, total) : all.subList(from, from + 6);

        req.setAttribute("list", pageList);
        req.setAttribute("page", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("total", total);
        req.setAttribute("clubId", clubId == null ? "" : clubId);
        req.setAttribute("keyword", keyword == null ? "" : keyword);
        req.setAttribute("clubs", new ClubService().findAll());
        req.getRequestDispatcher("/WEB-INF/views/activity/list.jsp").forward(req, resp);
    }
}
