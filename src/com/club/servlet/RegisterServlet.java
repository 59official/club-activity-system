package com.club.servlet;

import com.club.entity.User;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 学生报名 / 取消报名。 */
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        String action = req.getParameter("action");

        RegistrationService service = new RegistrationService();
        String msg;
        if ("cancel".equals(action)) {
            msg = service.cancel(activityId, user.getId());
        } else {
            msg = service.register(activityId, user.getId());
        }
        req.setAttribute("msg", msg);
        req.setAttribute("activityId", activityId);
        req.setAttribute("action", action);
        req.getRequestDispatcher("/WEB-INF/views/student/registerResult.jsp").forward(req, resp);
    }
}
