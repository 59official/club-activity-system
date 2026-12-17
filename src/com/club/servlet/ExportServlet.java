package com.club.servlet;

import com.club.entity.Registration;
import com.club.service.RegistrationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;

/** 导出签到表 CSV（Excel 可直接打开）。 */
public class ExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int activityId = Integer.parseInt(req.getPathInfo().substring(1));
        List<Registration> list = new RegistrationService().listByActivity(activityId);

        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=signin_" + activityId + ".csv");
        try (OutputStream os = resp.getOutputStream();
             Writer w = new OutputStreamWriter(os, StandardCharsets.UTF_8)) {
            w.write('\ufeff'); // BOM，Excel 识别 UTF-8
            w.write("序号,姓名,账号,活动,报名时间,签到状态,签到方式\n");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            int i = 1;
            for (Registration r : list) {
                String method = "SIGNED".equals(r.getStatus()) ? "已签到" : "-";
                w.write(i + "," + safe(r.getRealName()) + "," + safe(r.getUserName())
                        + "," + safe(r.getActivityTitle()) + ","
                        + (r.getRegisteredAt() == null ? "" : sdf.format(r.getRegisteredAt()))
                        + "," + statusText(r.getStatus()) + "," + method + "\n");
                i++;
            }
        }
    }

    private String statusText(String s) {
        if ("REGISTERED".equals(s)) return "已报名未签到";
        if ("SIGNED".equals(s)) return "已签到";
        if ("ABSENT".equals(s)) return "缺席";
        return s;
    }

    private String safe(String s) {
        return s == null ? "" : s.replace(",", "，");
    }
}
