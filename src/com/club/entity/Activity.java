package com.club.entity;

import java.sql.Timestamp;

public class Activity {
    private Integer id;
    private Integer clubId;
    private String clubName;
    private String title;
    private String content;
    private String location;
    private Timestamp activityTime;
    private Integer quota;
    private Timestamp regDeadline;
    private String signCode;
    private Integer regOpen;
    private Integer status;
    private Integer registeredCount;
    private Integer remain;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Timestamp getActivityTime() { return activityTime; }
    public void setActivityTime(Timestamp activityTime) { this.activityTime = activityTime; }
    public Integer getQuota() { return quota; }
    public void setQuota(Integer quota) { this.quota = quota; }
    public Timestamp getRegDeadline() { return regDeadline; }
    public void setRegDeadline(Timestamp regDeadline) { this.regDeadline = regDeadline; }
    public String getSignCode() { return signCode; }
    public void setSignCode(String signCode) { this.signCode = signCode; }
    public Integer getRegOpen() { return regOpen; }
    public void setRegOpen(Integer regOpen) { this.regOpen = regOpen; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Integer registeredCount) { this.registeredCount = registeredCount; }
    public Integer getRemain() { return remain; }
    public void setRemain(Integer remain) { this.remain = remain; }
}
