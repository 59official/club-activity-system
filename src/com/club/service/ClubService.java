package com.club.service;

import com.club.dao.ClubDao;
import com.club.dao.UserDao;
import com.club.entity.Club;
import com.club.entity.User;

public class ClubService {

    private final ClubDao dao = new ClubDao();
    private final UserDao userDao = new UserDao();
    private final UserService userService = new UserService();

    public java.util.List<Club> findAll() {
        return dao.findAll();
    }

    /** 创建社团并同时创建负责人账号（事务：账号失败则社团不落库）。 */
    public String createWithLeader(Club c, String leaderUsername, String rawPassword, String realName) {
        User leader = new User();
        leader.setUsername(leaderUsername);
        leader.setRealName(realName);
        leader.setRole("leader");
        leader.setClubId(null);
        leader.setEnabled(1);
        try {
            int userRows = userService.createUser(leader, rawPassword);
            if (userRows <= 0) return "创建负责人账号失败";
            leader = userDao.findByUsername(leaderUsername);
            c.setLeaderId(leader.getId());
            int clubRows = dao.insert(c);
            if (clubRows <= 0) return "创建社团失败";
            Club saved = dao.findByName(c.getName());
            dao.updateLeaderClub(leader.getId(), saved.getId());
            return "OK";
        } catch (Exception e) {
            return "创建失败：" + e.getMessage();
        }
    }

    public int approve(int id) { return dao.approve(id); }
    public int reject(int id) { return dao.reject(id); }
}
