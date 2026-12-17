package com.club.dao;

import com.club.entity.Announcement;
import com.club.util.DBUtil;

import java.util.List;

/** 系统公告 DAO。 */
public class AnnouncementDao {

    public List<Announcement> findAll() {
        return DBUtil.queryList(
            "SELECT a.*, u.real_name AS admin_name FROM announcement a " +
            "LEFT JOIN sys_user u ON u.id = a.admin_id ORDER BY a.created_at DESC, a.id DESC",
            Announcement.class);
    }

    public Announcement findById(int id) {
        return DBUtil.queryOne("SELECT * FROM announcement WHERE id = ?", Announcement.class, id);
    }

    public int insert(Announcement a) {
        return DBUtil.update("INSERT INTO announcement(title, content, admin_id) VALUES(?,?,?)",
                a.getTitle(), a.getContent(), a.getAdminId());
    }

    public int delete(int id) {
        return DBUtil.update("DELETE FROM announcement WHERE id = ?", id);
    }

    public int count() {
        Integer n = DBUtil.queryOne("SELECT COUNT(*) FROM announcement", Integer.class);
        return n == null ? 0 : n;
    }
}
