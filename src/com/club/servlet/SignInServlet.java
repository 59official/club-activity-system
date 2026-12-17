package com.club.servlet;

import com.club.entity.User;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 学生现场签到（输入签到码）。 */
public class SignInServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/student/signIn.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int activityId = Integer.parseInt(req.getParameter("activityId"));
        String code = req.getParameter("code");
        String msg = new RegistrationService().signInByCode(activityId, user.getId(), code);
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.setAttribute("code", code);
        req.getRequestDispatcher("/WEB-INF/views/student/signResult.jsp").forward(req, resp);
    }
}
