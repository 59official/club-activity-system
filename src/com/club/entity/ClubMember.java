package com.club.entity;

import java.util.Date;

/** 社团成员（sys_user 学生 与 club 的多对多关联）。 */
public class ClubMember {
    private Integer id;
    private Integer clubId;
    private Integer userId;
    private Date joinedAt;

    /** 联表查询出的展示字段 */
    private String username;
    private String realName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Date getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Date joinedAt) { this.joinedAt = joinedAt; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
}
