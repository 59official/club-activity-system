package com.club.dao;

import com.club.entity.Activity;
import com.club.util.DBUtil;

import java.util.List;

public class ActivityDao {

    private static final String JOIN =
        "SELECT a.*, c.name AS clubName, u.real_name AS leaderName, " +
        " (SELECT COUNT(*) FROM registration r WHERE r.activity_id = a.id) AS registeredCount " +
        "FROM activity a JOIN club c ON c.id = a.club_id " +
        "LEFT JOIN sys_user u ON u.id = c.leader_id ";

    /** 公开列表：审核通过、报名中或进行中（未归档），按活动时间升序。 */
    public List<Activity> findPublic(String clubId, String keyword) {
        StringBuilder sql = new StringBuilder(JOIN + " WHERE a.audit_status = 'APPROVED' AND a.status IN (0,1)");
        List<Object> params = new java.util.ArrayList<>();
        if (clubId != null && !clubId.isEmpty()) {
            sql.append(" AND a.club_id = ?");
            params.add(Integer.parseInt(clubId));
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (a.title LIKE ? OR a.content LIKE ?)");
            String kw = "%" + keyword + "%";
            params.add(kw);
            params.add(kw);
        }
        sql.append(" ORDER BY a.activity_time");
        return DBUtil.queryList(sql.toString(), Activity.class,
                params.toArray(new Object[0]));
    }

    public Activity findById(int id) {
        return DBUtil.queryOne(
            JOIN + " WHERE a.id = ?", Activity.class, id);
    }

    public List<Activity> findByLeader(int leaderId, int clubId) {
        return DBUtil.queryList(
            JOIN + " WHERE c.leader_id = ? AND a.club_id = ? ORDER BY a.activity_time DESC",
            Activity.class, leaderId, clubId);
    }

    public List<Activity> findByClub(int clubId) {
        return DBUtil.queryList(
            JOIN + " WHERE a.club_id = ? ORDER BY a.activity_time DESC", Activity.class, clubId);
    }

    /** 负责人提交活动申请：新申请固定为 PENDING，等待社团管理员审核。 */
    public int insert(Activity a) {
        return DBUtil.update(
            "INSERT INTO activity(club_id, title, content, location, activity_time, quota, reg_deadline, sign_code, reg_open, status, audit_status, apply_time) " +
            "VALUES(?,?,?,?,?,?,?,?,?,0,'PENDING',NOW())",
            a.getClubId(), a.getTitle(), a.getContent(), a.getLocation(),
            a.getActivityTime(), a.getQuota(), a.getRegDeadline(), a.getSignCode(), a.getRegOpen());
    }

    /** 管理员审核列表：待审核在前，其次已驳回、已通过；同状态内新的在前。 */
    public List<Activity> findAllForAudit() {
        return DBUtil.queryList(
            JOIN + " ORDER BY CASE a.audit_status WHEN 'PENDING' THEN 0 WHEN 'REJECTED' THEN 1 ELSE 2 END, " +
            "COALESCE(a.apply_time, a.created_at) DESC, a.id DESC", Activity.class);
    }

    public int countByAuditStatus(String auditStatus) {
        return DBUtil.queryOne(
            "SELECT COUNT(*) FROM activity WHERE audit_status = ?", Integer.class, auditStatus);
    }

    /** 写入审核结果；仅对仍处于 PENDING 的申请生效，防止重复审核。 */
    public int updateAudit(int id, String auditStatus, String remark, java.sql.Timestamp auditTime) {
        return DBUtil.update(
            "UPDATE activity SET audit_status = ?, audit_remark = ?, audit_time = ? WHERE id = ? AND audit_status = 'PENDING'",
            auditStatus, remark, auditTime, id);
    }

    /** 报名人数。 */
    public int countRegistered(int activityId) {
        return DBUtil.queryOne(
            "SELECT COUNT(*) FROM registration WHERE activity_id = ?", Integer.class, activityId);
    }

    /** 原子关闭报名：仅当仍开放时置 0，防并发满员。 */
    public int closeRegOpen(int activityId) {
        return DBUtil.update(
            "UPDATE activity SET reg_open = 0 WHERE id = ? AND reg_open = 1", activityId);
    }

    /** 取消报名释放名额后重新开放报名：仅对审核通过且仍在报名中的活动生效。 */
    public int reopenRegOpen(int activityId) {
        return DBUtil.update(
            "UPDATE activity SET reg_open = 1 WHERE id = ? AND reg_open = 0 AND status = 0 AND audit_status = 'APPROVED'", activityId);
    }

    public int updateStatus(int id, int status) {
        return DBUtil.update("UPDATE activity SET status = ? WHERE id = ?", status, id);
    }

    /** 社团管理员「正在进行的活动」：已通过审核且尚未归档/终止（报名中或进行中）。 */
    public List<Activity> findOngoing() {
        return DBUtil.queryList(
            JOIN + " WHERE a.audit_status = 'APPROVED' AND a.status IN (0,1) ORDER BY a.activity_time, a.id DESC",
            Activity.class);
    }

    /** 管理员终止活动：状态置 4（已终止）并关闭报名；仅对尚未结束的活动生效。 */
    public int terminate(int activityId) {
        return DBUtil.update(
            "UPDATE activity SET status = 4, reg_open = 0 WHERE id = ? AND status IN (0,1)", activityId);
    }

    public int updateSignCode(int id, String code) {
        return DBUtil.update("UPDATE activity SET sign_code = ? WHERE id = ?", code, id);
    }
}
