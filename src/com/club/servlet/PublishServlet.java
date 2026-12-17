package com.club.servlet;

import com.club.dao.ClubDao;
import com.club.entity.Activity;
import com.club.entity.Club;
import com.club.entity.User;
import com.club.service.ActivityService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 负责人发布活动。
 * 校验失败时把用户填写的原值（form）和逐字段错误（errors）带回页面，
 * 页面在对应输入框下标红提示，已经填好的内容不会丢。
 */
public class PublishServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        exposeClub(req);
        req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
    }

    /** 页面显示"主办社团"，让负责人知道申请将以哪个社团的名义提交。 */
    private void exposeClub(HttpServletRequest req) {
        User user = (User) req.getSession().getAttribute("user");
        if (user != null) {
            Club club = new ClubDao().findByLeaderId(user.getId());
            req.setAttribute("club", club);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<String, String> form = new LinkedHashMap<>();
        String[] keys = {"title", "content", "activityTime", "location", "quota", "regDeadline"};
        for (String k : keys) {
            String v = req.getParameter(k);
            form.put(k, v == null ? "" : v.trim());
        }

        Map<String, String> errors = new LinkedHashMap<>();
        Activity a = new Activity();

        String title = form.get("title");
        if (title.isEmpty()) errors.put("title", "请填写活动名称");
        else if (title.length() > 60) errors.put("title", "活动名称最多 60 个字");
        a.setTitle(title);

        String content = form.get("content");
        if (content.length() > 500) errors.put("content", "活动说明最多 500 个字");
        a.setContent(content);

        String location = form.get("location");
        if (location.isEmpty()) errors.put("location", "请填写活动地点");
        else if (location.length() > 80) errors.put("location", "活动地点最多 80 个字");
        a.setLocation(location);

        String quotaRaw = form.get("quota");
        if (quotaRaw.isEmpty()) {
            errors.put("quota", "请填写名额上限");
        } else {
            try {
                int quota = Integer.parseInt(quotaRaw);
                if (quota <= 0) errors.put("quota", "名额上限必须是大于 0 的整数");
                else if (quota > 1000) errors.put("quota", "名额上限不能超过 1000 人");
                else a.setQuota(quota);
            } catch (NumberFormatException e) {
                errors.put("quota", "名额上限必须是整数（例如 30）");
            }
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        sdf.setLenient(false);
        Timestamp activityTime = parseTime(form.get("activityTime"), "activityTime", "活动时间", errors, sdf);
        Timestamp regDeadline = parseTime(form.get("regDeadline"), "regDeadline", "报名截止时间", errors, sdf);
        a.setActivityTime(activityTime);
        a.setRegDeadline(regDeadline);

        Timestamp now = new Timestamp(System.currentTimeMillis());
        if (activityTime != null && !activityTime.after(now)) {
            errors.putIfAbsent("activityTime", "活动时间必须晚于当前时间");
        }
        if (regDeadline != null) {
            if (!regDeadline.after(now)) {
                errors.putIfAbsent("regDeadline", "报名截止时间必须晚于当前时间");
            } else if (activityTime != null && !regDeadline.before(activityTime)) {
                errors.putIfAbsent("regDeadline", "报名截止时间必须早于活动时间");
            }
        }

        if (errors.isEmpty()) {
            User user = (User) req.getSession().getAttribute("user");
            String msg = new ActivityService().publish(a, user.getId());
            if (!"OK".equals(msg)) {
                errors.put("_form", msg);
            }
        }

        if (!errors.isEmpty()) {
            req.setAttribute("form", form);
            req.setAttribute("errors", errors);
            exposeClub(req);
            req.getRequestDispatcher("/WEB-INF/views/leader/publish.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/leader/activities?ok=publish");
    }

    private Timestamp parseTime(String raw, String field, String label,
                                Map<String, String> errors, SimpleDateFormat sdf) {
        if (raw == null || raw.isEmpty()) {
            errors.put(field, "请选择" + label);
            return null;
        }
        ParsePosition pos = new ParsePosition(0);
        java.util.Date d = sdf.parse(raw, pos);
        if (d == null || pos.getIndex() != raw.length()) {
            errors.put(field, label + "格式不正确，请用时间选择器重新选择");
            return null;
        }
        return new Timestamp(d.getTime());
    }
}
