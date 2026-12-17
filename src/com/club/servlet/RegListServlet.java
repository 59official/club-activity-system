package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 负责人查看活动报名名单 + 签到状态。 */
public class RegListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        List<Registration> list = new RegistrationService().listByActivity(activityId);
        req.setAttribute("list", list);
        req.setAttribute("activityId", activityId);
        req.getRequestDispatcher("/WEB-INF/views/leader/regList.jsp").forward(req, resp);
    }
}
