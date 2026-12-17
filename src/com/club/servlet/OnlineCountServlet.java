package com.club.servlet;

import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** AJAX 返回当前在线人数。 */
public class OnlineCountServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        Integer count = (Integer) getServletContext().getAttribute("onlineCount");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"online\":" + (count == null ? 0 : count)
                + ",\"user\":\"" + (user == null ? "guest" : user.getUsername()) + "\"}");
    }
}
