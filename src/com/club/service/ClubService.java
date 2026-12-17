package com.club.service;

import com.club.dao.ClubDao;
import com.club.dao.UserDao;
import com.club.entity.Club;
import com.club.entity.User;
import com.club.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ClubService {

    private final ClubDao dao = new ClubDao();
    private final UserDao userDao = new UserDao();
    private final UserService userService = new UserService();

    public java.util.List<Club> findAll() {
        return dao.findAll();
    }

    /** 管理后台：社团 + 对应社团账号信息。 */
    public List<Club> findAllWithLeader() {
        return dao.findAllWithLeader();
    }

    /** 创建社团并同时创建负责人账号。 */
    public String createWithLeader(Club c, String leaderUsername, String rawPassword, String realName) {
        String name = c.getName() == null ? "" : c.getName().trim();
        String desc = c.getDescription() == null ? "" : c.getDescription().trim();
        String uname = leaderUsername == null ? "" : leaderUsername.trim();
        String rname = realName == null ? "" : realName.trim();
        String pwd = rawPassword == null ? "" : rawPassword;

        if (name.isEmpty()) return "社团名称不能为空";
        if (name.length() > 30) return "社团名称不能超过 30 个字";
        if (dao.findByName(name) != null) return "社团名称「" + name + "」已存在";
        if (desc.length() > 200) return "社团简介不能超过 200 个字";
        if (uname.isEmpty()) return "请填写社团账号（负责人登录名）";
        if (!uname.matches("[A-Za-z0-9_]{3,20}")) return "社团账号须为 3–20 位的字母、数字或下划线";
        if (userDao.findByUsername(uname) != null) return "社团账号「" + uname + "」已存在";
        if (rname.isEmpty()) return "请填写负责人姓名";
        if (rname.length() < 2 || rname.length() > 20) return "负责人姓名须为 2–20 个字";
        if (pwd.length() < 6 || pwd.length() > 32) return "初始密码长度须为 6–32 位";

        User leader = new User();
        leader.setUsername(uname);
        leader.setRealName(rname);
        leader.setRole("leader");
        leader.setClubId(null);
        leader.setEnabled(1);
        try {
            int userRows = userService.createUser(leader, pwd);
            if (userRows <= 0) return "创建负责人账号失败";
            leader = userDao.findByUsername(uname);
            c.setName(name);
            c.setDescription(desc);
            c.setLeaderId(leader.getId());
            c.setPublishPermission(1);
            int clubRows = dao.insert(c);
            if (clubRows <= 0) return "创建社团失败";
            Club saved = dao.findByName(name);
            dao.updateLeaderClub(leader.getId(), saved.getId());
            return "OK";
        } catch (Exception e) {
            return "创建失败：" + e.getMessage();
        }
    }

    public int approve(int id) { return dao.approve(id); }
    public int reject(int id) { return dao.reject(id); }

    /** 管理员把社团账号的密码重置为 123456。 */
    public String resetLeaderPassword(int clubId) {
        Club c = dao.findById(clubId);
        if (c == null) return "社团不存在";
        if (c.getLeaderId() == null) return "该社团没有社团账号";
        return userService.resetPassword(c.getLeaderId())
                ? "已把「" + c.getName() + "」的社团账号密码重置为 123456"
                : "重置失败";
    }

    /** 管理员停用 / 启用社团账号。 */
    public String toggleLeaderEnabled(int clubId) {
        Club c = dao.findById(clubId);
        if (c == null) return "社团不存在";
        if (c.getLeaderId() == null) return "该社团没有社团账号";
        User leader = userDao.findById(c.getLeaderId());
        if (leader == null) return "社团账号不存在";
        userService.toggleEnabled(leader.getId());
        return (leader.getEnabled() != null && leader.getEnabled() == 1 ? "已停用" : "已启用")
                + "社团账号「" + leader.getUsername() + "」";
    }

    /** 管理员删除社团：连带其活动、报名、签到、成员、入团申请，以及社团账号（事务）。 */
    public String deleteClub(final int clubId) {
        final Club c = dao.findById(clubId);
        if (c == null) return "社团不存在";
        final Integer leaderId = c.getLeaderId();
        try {
            int rows = DBUtil.doInTransaction(new DBUtil.TxWork() {
                public int run(Connection conn) throws SQLException {
                    DBUtil.update(conn, "DELETE FROM sign_record WHERE activity_id IN (SELECT id FROM activity WHERE club_id = ?)", clubId);
                    DBUtil.update(conn, "DELETE FROM registration WHERE activity_id IN (SELECT id FROM activity WHERE club_id = ?)", clubId);
                    DBUtil.update(conn, "DELETE FROM activity WHERE club_id = ?", clubId);
                    DBUtil.update(conn, "DELETE FROM club_apply WHERE club_id = ?", clubId);
                    DBUtil.update(conn, "DELETE FROM club_member WHERE club_id = ?", clubId);
                    int n = DBUtil.update(conn, "DELETE FROM club WHERE id = ?", clubId);
                    if (leaderId != null) {
                        DBUtil.update(conn, "DELETE FROM sys_user WHERE id = ? AND role = 'leader'", leaderId);
                    }
                    return n;
                }
            });
            return rows > 0 ? "已删除社团「" + c.getName() + "」及其相关数据" : "删除失败";
        } catch (RuntimeException e) {
            return "删除失败：" + e.getMessage();
        }
    }
}
