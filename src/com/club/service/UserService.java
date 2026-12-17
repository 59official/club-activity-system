package com.club.service;

import com.club.dao.UserDao;
import com.club.entity.User;
import com.club.util.MD5Util;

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
}
