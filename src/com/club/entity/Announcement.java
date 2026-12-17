package com.club.entity;

import java.sql.Timestamp;

/** 系统公告：管理员发布，所有人可见。 */
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private Integer adminId;
    private Timestamp createdAt;

    /** 联表查询出的展示字段 */
    private String adminName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
}
