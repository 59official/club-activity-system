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
    /** 审核状态：PENDING 待审核 / APPROVED 已通过 / REJECTED 已驳回 */
    private String auditStatus;
    /** 审核意见（驳回理由） */
    private String auditRemark;
    /** 申请提交时间 */
    private Timestamp applyTime;
    /** 审核时间 */
    private Timestamp auditTime;
    /** 主办社团的负责人姓名（JOIN sys_user 得到） */
    private String leaderName;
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
    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public Timestamp getApplyTime() { return applyTime; }
    public void setApplyTime(Timestamp applyTime) { this.applyTime = applyTime; }
    public Timestamp getAuditTime() { return auditTime; }
    public void setAuditTime(Timestamp auditTime) { this.auditTime = auditTime; }
    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public Integer getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Integer registeredCount) { this.registeredCount = registeredCount; }
    public Integer getRemain() { return remain; }
    public void setRemain(Integer remain) { this.remain = remain; }
}
