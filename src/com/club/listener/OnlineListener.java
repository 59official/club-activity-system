package com.club.listener;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * 在线人数统计：每个会话 +1，销毁 -1，存入 application 域。
 */
@WebListener
public class OnlineListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext app = se.getSession().getServletContext();
        Integer count = (Integer) app.getAttribute("onlineCount");
        if (count == null) count = 0;
        app.setAttribute("onlineCount", count + 1);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext app = se.getSession().getServletContext();
        Integer count = (Integer) app.getAttribute("onlineCount");
        if (count == null) count = 0;
        app.setAttribute("onlineCount", Math.max(0, count - 1));
    }
}
