package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.ClubDao;
import com.club.entity.Activity;
import com.club.entity.Club;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Random;

/** 活动业务逻辑：发布校验、满员自动关闭、归档等。 */
public class ActivityService {

    private final ActivityDao dao = new ActivityDao();
    private final ClubDao clubDao = new ClubDao();

    public List<Activity> findPublic(String clubId, String keyword) {
        return dao.findPublic(clubId, keyword);
    }

    public Activity findById(int id) {
        return dao.findById(id);
    }

    public List<Activity> findByLeader(int leaderId, int clubId) {
        return dao.findByLeader(leaderId, clubId);
    }

    /** 生成 6 位数字签到码。 */
    public String genSignCode() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }

    /**
     * 发布活动（负责人）。
     * 约束：社团须有发布权限；活动时间/截止时间合法；名额>0；截止时间须晚于现在。
     */
    public String publish(Activity a, int leaderId) {
        Club club = clubDao.findAll().stream()
                .filter(c -> c.getLeaderId() != null && c.getLeaderId() == leaderId).findFirst().orElse(null);
        if (club == null) return "未找到你负责的社团";
        if (club.getPublishPermission() == null || club.getPublishPermission() != 1) {
            return "你的社团发布权限尚未通过管理员审核，不能发布活动";
        }
        if (a.getActivityTime() == null || a.getActivityTime().before(new Timestamp(System.currentTimeMillis()))) {
            return "活动时间必须晚于当前时间";
        }
        if (a.getRegDeadline() == null || a.getRegDeadline().after(a.getActivityTime())) {
            return "报名截止时间必须早于活动时间";
        }
        if (a.getRegDeadline().before(new Timestamp(System.currentTimeMillis()))) {
            return "报名截止时间必须晚于当前时间";
        }
        if (a.getQuota() == null || a.getQuota() <= 0) return "名额上限必须大于 0";
        if (a.getTitle() == null || a.getTitle().trim().isEmpty()) return "活动名称不能为空";
        if (a.getLocation() == null || a.getLocation().trim().isEmpty()) return "活动地点不能为空";
        a.setClubId(club.getId());
        a.setSignCode(genSignCode());
        a.setRegOpen(1);
        dao.insert(a);
        return "OK";
    }

    /** 活动结束后归档（负责人），归档后退出公开列表。 */
    public String archive(int activityId, int leaderId) {
        Activity a = dao.findById(activityId);
        if (a == null) return "活动不存在";
        Club club = clubDao.findAll().stream()
                .filter(c -> c.getLeaderId() != null && a.getClubId() != null && c.getId() == a.getClubId()).findFirst().orElse(null);
        if (club == null || club.getLeaderId() == null || club.getLeaderId() != leaderId) {
            return "只能归档自己社团的活动";
        }
        if (a.getStatus() != null && a.getStatus() == 3) return "活动已归档";
        if (a.getActivityTime() == null
                || a.getActivityTime().after(new Timestamp(System.currentTimeMillis()))) {
            return "活动尚未开始，不能归档";
        }
        dao.updateStatus(activityId, 3);
        return "OK";
    }

    /** 结束报名（满员自动调用）。 */
    public void closeIfFull(Activity a) {
        int count = dao.countRegistered(a.getId());
        if (a.getQuota() != null && count >= a.getQuota()) {
            dao.closeRegOpen(a.getId());
            a.setRegOpen(0);
        }
    }

    public static String fmt(Timestamp t) {
        if (t == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(t);
    }
}
