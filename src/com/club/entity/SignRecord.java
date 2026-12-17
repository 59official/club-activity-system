package com.club.entity;

import java.sql.Timestamp;

public class SignRecord {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String userName;
    private String method;    // CODE / FORM
    private Timestamp signedAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public Timestamp getSignedAt() { return signedAt; }
    public void setSignedAt(Timestamp signedAt) { this.signedAt = signedAt; }
}
