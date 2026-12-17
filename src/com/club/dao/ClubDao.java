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

    public int updateLeaderClub(int leaderId, Integer clubId) {
        return DBUtil.update("UPDATE sys_user SET club_id = ? WHERE id = ?", clubId, leaderId);
    }
}
