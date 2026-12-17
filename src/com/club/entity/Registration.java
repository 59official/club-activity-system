package com.club.entity;

import java.sql.Timestamp;

public class Registration {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String userName;
    private String realName;
    private String activityTitle;
    private String clubName;
    private Timestamp activityTime;
    private String status;   // REGISTERED / SIGNED / ABSENT
    private Timestamp registeredAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getActivityTitle() { return activityTitle; }
    public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public Timestamp getActivityTime() { return activityTime; }
    public void setActivityTime(Timestamp activityTime) { this.activityTime = activityTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Timestamp registeredAt) { this.registeredAt = registeredAt; }
}
