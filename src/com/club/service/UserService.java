package com.club.service;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.util.DBUtil;
import com.club.util.MD5Util;

import java.sql.Connection;
import java.sql.SQLException;

public class UserService {

    private final UserDao dao = new UserDao();

    /** 登录校验：用户名 + 密码（MD5(用户名+密码)）。 */
    public User login(String username, String password) {
        User u = dao.findByUsername(username);
        if (u == null) {
            return null;
        }
        if (!u.getPassword().equals(MD5Util.md5(username + password))) {
            return null;
        }
        if (u.getEnabled() != null && u.getEnabled() == 0) {
            return null;
        }
        return u;
    }

    public int createUser(User u, String rawPassword) {
        u.setPassword(MD5Util.md5(u.getUsername() + rawPassword));
        if (u.getEnabled() == null) u.setEnabled(1);
        return dao.insert(u);
    }

    public int toggleEnabled(int id) {
        User u = dao.findById(id);
        int target = (u.getEnabled() != null && u.getEnabled() == 1) ? 0 : 1;
        return dao.updateEnabled(id, target);
    }

    /** 管理员把某个账号的密码重置为 123456。返回是否成功。 */
    public boolean resetPassword(int id) {
        User u = dao.findById(id);
        if (u == null) {
            return false;
        }
        return dao.updatePassword(id, MD5Util.md5(u.getUsername() + "123456")) > 0;
    }

    /** 学生本人修改密码。返回 "OK" 或错误提示。 */
    public String changePassword(int userId, String oldPassword, String newPassword, String confirm) {
        User u = dao.findById(userId);
        if (u == null) {
            return "账号不存在";
        }
        if (oldPassword == null || !u.getPassword().equals(MD5Util.md5(u.getUsername() + oldPassword))) {
            return "原密码不正确";
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 32) {
            return "新密码长度须为 6-32 位";
        }
        if (!newPassword.equals(confirm)) {
            return "两次输入的新密码不一致";
        }
        if (newPassword.equals(oldPassword)) {
            return "新密码不能与原密码相同";
        }
        dao.updatePassword(userId, MD5Util.md5(u.getUsername() + newPassword));
        return "OK";
    }

    /** 管理员删除学生账号：连带清理该生的报名、签到、社团成员、入团申请记录（事务）。 */
    public String deleteStudent(int id) {
        final User u = dao.findById(id);
        if (u == null) {
            return "账号不存在";
        }
        if (!"student".equals(u.getRole())) {
            return "只能删除学生账号";
        }
        try {
            int rows = DBUtil.doInTransaction(new DBUtil.TxWork() {
                public int run(Connection c) throws SQLException {
                    DBUtil.update(c, "DELETE FROM sign_record WHERE user_id = ?", id);
                    DBUtil.update(c, "DELETE FROM registration WHERE user_id = ?", id);
                    DBUtil.update(c, "DELETE FROM club_member WHERE user_id = ?", id);
                    DBUtil.update(c, "DELETE FROM club_apply WHERE user_id = ?", id);
                    return DBUtil.update(c, "DELETE FROM sys_user WHERE id = ? AND role = 'student'", id);
                }
            });
            return rows > 0 ? "OK" : "删除失败，请稍后再试";
        } catch (RuntimeException e) {
            return "删除失败：" + e.getMessage();
        }
    }
}
