package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 负责人表单签到 / 标记缺席。 */
public class LeaderSignServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        int regId = Integer.parseInt(req.getParameter("regId"));
        RegistrationService service = new RegistrationService();
        String msg;
        if ("absent".equals(action)) {
            msg = service.markAbsent(regId) > 0 ? "已标记缺席" : "操作失败";
        } else {
            msg = service.markSigned(regId) > 0 ? "已确认签到" : "操作失败";
        }
        req.setAttribute("msg", msg);
        req.setAttribute("back", req.getParameter("back"));
        req.getRequestDispatcher("/WEB-INF/views/leader/signResult.jsp").forward(req, resp);
    }
}
