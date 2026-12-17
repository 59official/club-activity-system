package com.club.entity;

import java.sql.Timestamp;

/** 入团申请：学生提交 → 社团负责人审核。 */
public class ClubApply {
    private Integer id;
    private Integer clubId;
    private Integer userId;
    private String reason;
    private String status;        // PENDING / APPROVED / REJECTED
    private Timestamp applyTime;
    private Timestamp auditTime;
    private String auditRemark;

    /** 联表查询出的展示字段 */
    private String username;
    private String realName;
    private String clubName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getApplyTime() { return applyTime; }
    public void setApplyTime(Timestamp applyTime) { this.applyTime = applyTime; }
    public Timestamp getAuditTime() { return auditTime; }
    public void setAuditTime(Timestamp auditTime) { this.auditTime = auditTime; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
}
