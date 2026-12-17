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
        a.setAuditStatus("PENDING");
        dao.insert(a);
        return "OK";
    }

    /** 管理员审核列表（待审核在前）。 */
    public List<Activity> findAllForAudit() {
        return dao.findAllForAudit();
    }

    /** 待审核的活动申请数量。 */
    public int countPending() {
        return dao.countByAuditStatus("PENDING");
    }

    /**
     * 社团管理员审核活动申请。
     * 通过：活动出现在活动大厅并可报名；驳回：需填写（或自动生成）理由。
     */
    public String audit(int activityId, boolean approve, String remark) {
        Activity a = dao.findById(activityId);
        if (a == null) return "活动不存在";
        if (!"PENDING".equals(a.getAuditStatus())) return "该活动申请已经审核过，不能重复操作";
        if (approve && (a.getActivityTime() == null
                || !a.getActivityTime().after(new Timestamp(System.currentTimeMillis())))) {
            return "活动时间已过，不能通过审核，请驳回该申请";
        }
        String r = remark == null ? "" : remark.trim();
        if (r.length() > 255) r = r.substring(0, 255);
        if (!approve && r.isEmpty()) r = "未通过社团管理员审核";
        int rows = dao.updateAudit(activityId, approve ? "APPROVED" : "REJECTED", r,
                new Timestamp(System.currentTimeMillis()));
        if (rows <= 0) return "该活动申请已经审核过，不能重复操作";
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

    /** 正在进行（已通过审核、尚未归档/终止）的活动，供社团管理员管理。 */
    public List<Activity> findOngoing() {
        return dao.findOngoing();
    }

    /**
     * 社团管理员终止活动：活动从活动大厅下架，不再接受报名与签到。
     * 状态 4 表示「已终止」，只有进行中（含报名中）的活动可以终止。
     */
    public String terminate(int activityId) {
        Activity a = dao.findById(activityId);
        if (a == null) return "活动不存在";
        if (a.getStatus() == null || (a.getStatus() != 0 && a.getStatus() != 1)) {
            return "该活动已结束、已归档或已终止，不能终止";
        }
        int rows = dao.terminate(activityId);
        if (rows <= 0) return "该活动已结束、已归档或已终止，不能终止";
        return "OK";
    }

    public static String fmt(Timestamp t) {
        if (t == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(t);
    }
}
