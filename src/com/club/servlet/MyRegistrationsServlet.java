package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class MyRegistrationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        com.club.entity.User user = (com.club.entity.User)
                req.getSession().getAttribute("user");
        List<Registration> list = new RegistrationService().listByUser(user.getId());
        req.setAttribute("list", list);
        req.getRequestDispatcher("/WEB-INF/views/student/myRegistrations.jsp").forward(req, resp);
    }
}
