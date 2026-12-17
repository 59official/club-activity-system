package com.club.dao;

import com.club.entity.Club;
import com.club.entity.ClubApply;
import com.club.entity.ClubMember;
import com.club.util.DBUtil;

import java.util.ArrayList;
import java.util.List;

/** 社团成员 / 入团申请：学生申请、负责人审核、成员名单。 */
public class ClubMemberDao {

    /**
     * 社团广场列表：每个社团带上 成员数、当前学生是否已加入、负责人姓名、当前学生的入团申请状态。
     */
    public List<Club> findAllWithMembership(int userId, String keyword) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT c.*, u.real_name AS leader_name, ");
        sql.append("(SELECT COUNT(*) FROM club_member m WHERE m.club_id = c.id) AS member_count, ");
        sql.append("(SELECT COUNT(*) FROM club_member m2 WHERE m2.club_id = c.id AND m2.user_id = ?) AS joined, ");
        sql.append("(SELECT ap.status FROM club_apply ap WHERE ap.club_id = c.id AND ap.user_id = ?) AS apply_status, ");
        sql.append("(SELECT ap.audit_remark FROM club_apply ap WHERE ap.club_id = c.id AND ap.user_id = ?) AS apply_remark ");
        sql.append("FROM club c LEFT JOIN sys_user u ON u.id = c.leader_id ");
        List<Object> params = new ArrayList<Object>();
        params.add(userId);
        params.add(userId);
        params.add(userId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("WHERE c.name LIKE ? OR IFNULL(c.description, '') LIKE ? ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY c.id");
        return DBUtil.queryList(sql.toString(), Club.class, params.toArray());
    }

    public boolean isMember(int clubId, int userId) {
        Integer n = DBUtil.queryOne(
                "SELECT COUNT(*) FROM club_member WHERE club_id = ? AND user_id = ?",
                Integer.class, clubId, userId);
        return n != null && n > 0;
    }

    /** 直接写入成员（审核通过时调用；已有则忽略）。 */
    public int join(int clubId, int userId) {
        return DBUtil.update("INSERT IGNORE INTO club_member(club_id, user_id) VALUES(?, ?)",
                clubId, userId);
    }

    public int quit(int clubId, int userId) {
        return DBUtil.update("DELETE FROM club_member WHERE club_id = ? AND user_id = ?",
                clubId, userId);
    }

    /** 某社团的成员名单（负责人查看）。 */
    public List<ClubMember> findByClub(int clubId) {
        return DBUtil.queryList(
                "SELECT m.*, u.username, u.real_name " +
                "FROM club_member m JOIN sys_user u ON u.id = m.user_id " +
                "WHERE m.club_id = ? ORDER BY m.joined_at DESC, m.id DESC",
                ClubMember.class, clubId);
    }

    public int countByClub(int clubId) {
        Integer n = DBUtil.queryOne("SELECT COUNT(*) FROM club_member WHERE club_id = ?",
                Integer.class, clubId);
        return n == null ? 0 : n;
    }

    /* ==================== 入团申请 ==================== */

    public String findApplyStatus(int clubId, int userId) {
        return DBUtil.queryOne(
                "SELECT status FROM club_apply WHERE club_id = ? AND user_id = ?",
                String.class, clubId, userId);
    }

    public ClubApply findApply(int id) {
        return DBUtil.queryOne(
                "SELECT a.*, u.username, u.real_name, c.name AS club_name " +
                "FROM club_apply a JOIN sys_user u ON u.id = a.user_id " +
                "JOIN club c ON c.id = a.club_id WHERE a.id = ?",
                ClubApply.class, id);
    }

    /** 学生提交入团申请：不存在则插入，曾申请被驳回 / 撤回的则重新变为待审核。 */
    public int apply(int clubId, int userId, String reason) {
        return DBUtil.update(
                "INSERT INTO club_apply(club_id, user_id, reason, status, apply_time) " +
                "VALUES(?,?,?,'PENDING',NOW()) " +
                "ON DUPLICATE KEY UPDATE reason = VALUES(reason), status = 'PENDING', apply_time = NOW(), " +
                "audit_time = NULL, audit_remark = NULL",
                clubId, userId, reason);
    }

    /** 学生撤回自己待审核的申请。 */
    public int withdraw(int clubId, int userId) {
        return DBUtil.update(
                "DELETE FROM club_apply WHERE club_id = ? AND user_id = ? AND status = 'PENDING'",
                clubId, userId);
    }

    /** 退团 / 被移出后清掉申请记录，允许重新申请。 */
    public int deleteApply(int clubId, int userId) {
        return DBUtil.update("DELETE FROM club_apply WHERE club_id = ? AND user_id = ?", clubId, userId);
    }

    /** 负责人查看本社团的入团申请：待审核排在最前。 */
    public List<ClubApply> findAppliesByClub(int clubId) {
        return DBUtil.queryList(
                "SELECT a.*, u.username, u.real_name, c.name AS club_name " +
                "FROM club_apply a JOIN sys_user u ON u.id = a.user_id " +
                "JOIN club c ON c.id = a.club_id WHERE a.club_id = ? " +
                "ORDER BY CASE a.status WHEN 'PENDING' THEN 0 WHEN 'REJECTED' THEN 1 ELSE 2 END, " +
                "a.apply_time DESC, a.id DESC",
                ClubApply.class, clubId);
    }

    /** 学生查看自己的入团申请（含被驳回 / 已通过）。 */
    public List<ClubApply> findAppliesByUser(int userId) {
        return DBUtil.queryList(
                "SELECT a.*, u.username, u.real_name, c.name AS club_name " +
                "FROM club_apply a JOIN sys_user u ON u.id = a.user_id " +
                "JOIN club c ON c.id = a.club_id WHERE a.user_id = ? " +
                "ORDER BY a.apply_time DESC, a.id DESC",
                ClubApply.class, userId);
    }

    public int approveApply(int applyId) {
        return DBUtil.update(
                "UPDATE club_apply SET status = 'APPROVED', audit_time = NOW(), audit_remark = NULL " +
                "WHERE id = ? AND status = 'PENDING'", applyId);
    }

    public int rejectApply(int applyId, String remark) {
        return DBUtil.update(
                "UPDATE club_apply SET status = 'REJECTED', audit_time = NOW(), audit_remark = ? " +
                "WHERE id = ? AND status = 'PENDING'", remark, applyId);
    }

    public int removeMember(int clubId, int userId) {
        return DBUtil.update("DELETE FROM club_member WHERE club_id = ? AND user_id = ?", clubId, userId);
    }

    public int countPending(int clubId) {
        Integer n = DBUtil.queryOne(
                "SELECT COUNT(*) FROM club_apply WHERE club_id = ? AND status = 'PENDING'",
                Integer.class, clubId);
        return n == null ? 0 : n;
    }

    public int countPendingAll() {
        Integer n = DBUtil.queryOne(
                "SELECT COUNT(*) FROM club_apply WHERE status = 'PENDING'", Integer.class);
        return n == null ? 0 : n;
    }
}
