package com.club.dao;

import com.club.entity.User;
import com.club.util.DBUtil;

import java.util.List;

public class UserDao {

    public User findByUsername(String username) {
        return DBUtil.queryOne(
            "SELECT * FROM sys_user WHERE username = ?", User.class, username);
    }

    public User findById(int id) {
        return DBUtil.queryOne("SELECT * FROM sys_user WHERE id = ?", User.class, id);
    }

    public int insert(User u) {
        return DBUtil.update(
            "INSERT INTO sys_user(username, password, real_name, role, club_id, enabled) VALUES(?,?,?,?,?,?)",
            u.getUsername(), u.getPassword(), u.getRealName(), u.getRole(), u.getClubId(), u.getEnabled());
    }

    public List<User> findAll() {
        return DBUtil.queryList("SELECT * FROM sys_user ORDER BY id", User.class);
    }

    public List<User> findByRole(String role) {
        return DBUtil.queryList("SELECT * FROM sys_user WHERE role = ? ORDER BY id", User.class, role);
    }

    public List<User> findStudents() {
        return DBUtil.queryList(
            "SELECT * FROM sys_user WHERE role = 'student' AND enabled = 1 ORDER BY id", User.class);
    }

    public int updateEnabled(int id, int enabled) {
        return DBUtil.update("UPDATE sys_user SET enabled = ? WHERE id = ?", enabled, id);
    }
}
