package com.club.dao;

import com.club.entity.Club;
import com.club.entity.ClubMember;
import com.club.util.DBUtil;

import java.util.ArrayList;
import java.util.List;

/** 社团成员：学生加入 / 退出社团、查看成员名单。 */
public class ClubMemberDao {

    /**
     * 社团广场列表：每个社团带上 成员数、当前学生是否已加入、负责人姓名。
     */
    public List<Club> findAllWithMembership(int userId, String keyword) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT c.*, u.real_name AS leader_name, ");
        sql.append("(SELECT COUNT(*) FROM club_member m WHERE m.club_id = c.id) AS member_count, ");
        sql.append("(SELECT COUNT(*) FROM club_member m2 WHERE m2.club_id = c.id AND m2.user_id = ?) AS joined ");
        sql.append("FROM club c LEFT JOIN sys_user u ON u.id = c.leader_id ");
        List<Object> params = new ArrayList<Object>();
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

    /** 加入社团：已有则忽略（唯一键兜底）。 */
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
}
