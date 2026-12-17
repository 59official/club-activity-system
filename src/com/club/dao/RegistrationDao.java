package com.club.dao;

import com.club.entity.Registration;
import com.club.util.DBUtil;

import java.util.List;

public class RegistrationDao {

    private static final String BASE =
        "SELECT r.*, u.username AS userName, u.real_name AS realName, a.title AS activityTitle, " +
        "c.name AS clubName, a.activity_time AS activityTime, " +
        "r.r_status AS status " +
        "FROM registration r " +
        "JOIN sys_user u ON u.id = r.user_id " +
        "JOIN activity a ON a.id = r.activity_id " +
        "JOIN club c ON c.id = a.club_id ";

    /** 活动报名名单（含未签到），按姓名排序。 */
    public List<Registration> findByActivity(int activityId) {
        return DBUtil.queryList(
            BASE + " WHERE r.activity_id = ? ORDER BY u.real_name", Registration.class, activityId);
    }

    /** 某人已报名的所有活动。 */
    public List<Registration> findByUser(int userId) {
        return DBUtil.queryList(
            BASE + " WHERE r.user_id = ? ORDER BY a.activity_time", Registration.class, userId);
    }

    public Registration find(int activityId, int userId) {
        return DBUtil.queryOne(
            BASE + " WHERE r.activity_id = ? AND r.user_id = ?", Registration.class, activityId, userId);
    }

    public int insert(int activityId, int userId) {
        return DBUtil.update(
            "INSERT INTO registration(activity_id, user_id, r_status) VALUES(?,?, 'REGISTERED')",
            activityId, userId);
    }

    public int updateStatus(int id, String status) {
        return DBUtil.update("UPDATE registration SET r_status = ? WHERE id = ?", status, id);
    }

    public int delete(int activityId, int userId) {
        return DBUtil.update(
            "DELETE FROM registration WHERE activity_id = ? AND user_id = ? AND r_status = 'REGISTERED'",
            activityId, userId);
    }

    public void insertSignRecord(int activityId, int userId, String method) {
        DBUtil.update(
            "INSERT INTO sign_record(activity_id, user_id, method) VALUES(?,?,?)",
            activityId, userId, method);
    }

    /** 各状态统计。 */
    public List<Object[]> countByStatus(int activityId) {
        return DBUtil.queryList(
            "SELECT r_status, COUNT(*) FROM registration WHERE activity_id = ? GROUP BY r_status",
            Object[].class, activityId);
    }
}
