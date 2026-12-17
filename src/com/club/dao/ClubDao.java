package com.club.dao;

import com.club.entity.Club;
import com.club.entity.User;
import com.club.util.DBUtil;

import java.util.List;

public class ClubDao {

    public List<Club> findAll() {
        return DBUtil.queryList(
            "SELECT c.* FROM club c ORDER BY c.id", Club.class);
    }

    /** 管理后台：社团 + 对应社团账号（负责人登录名 / 姓名 / 启用状态）。 */
    public List<Club> findAllWithLeader() {
        return DBUtil.queryList(
            "SELECT c.*, u.username AS leader_username, u.real_name AS leader_real_name, " +
            "u.enabled AS leader_enabled FROM club c LEFT JOIN sys_user u ON u.id = c.leader_id " +
            "ORDER BY c.id", Club.class);
    }

    public int insert(Club c) {
        return DBUtil.update(
            "INSERT INTO club(name, description, leader_id, publish_permission) VALUES(?,?,?,?)",
            c.getName(), c.getDescription(), c.getLeaderId(), c.getPublishPermission());
    }

    public int approve(int id) {
        return DBUtil.update("UPDATE club SET publish_permission = 1 WHERE id = ?", id);
    }

    public int reject(int id) {
        return DBUtil.update("UPDATE club SET publish_permission = 0 WHERE id = ?", id);
    }

    public Club findByName(String name) {
        return DBUtil.queryOne("SELECT * FROM club WHERE name = ?", Club.class, name);
    }

    public Club findById(int id) {
        return DBUtil.queryOne("SELECT * FROM club WHERE id = ?", Club.class, id);
    }

    /** 负责人名下的社团（按 leader_id 查，更可靠）。 */
    public Club findByLeaderId(int leaderId) {
        return DBUtil.queryOne("SELECT * FROM club WHERE leader_id = ?", Club.class, leaderId);
    }

    public int updateLeaderClub(int leaderId, Integer clubId) {
        return DBUtil.update("UPDATE sys_user SET club_id = ? WHERE id = ?", clubId, leaderId);
    }
}
