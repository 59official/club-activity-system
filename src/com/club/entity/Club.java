package com.club.entity;

public class Club {
    private Integer id;
    private String name;
    private String description;
    private Integer leaderId;
    private Integer publishPermission;

    /** 联表查询出的展示字段 */
    private String leaderName;
    private Integer memberCount;
    private Integer joined;

    /** 社团广场：当前学生的入团申请状态 / 驳回理由 */
    private String applyStatus;
    private String applyRemark;

    /** 管理后台：社团账号信息 */
    private String leaderUsername;
    private String leaderRealName;
    private Integer leaderEnabled;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getLeaderId() { return leaderId; }
    public void setLeaderId(Integer leaderId) { this.leaderId = leaderId; }
    public Integer getPublishPermission() { return publishPermission; }
    public void setPublishPermission(Integer publishPermission) { this.publishPermission = publishPermission; }

    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }
    public Integer getJoined() { return joined; }
    public void setJoined(Integer joined) { this.joined = joined; }
    public String getApplyStatus() { return applyStatus; }
    public void setApplyStatus(String applyStatus) { this.applyStatus = applyStatus; }
    public String getApplyRemark() { return applyRemark; }
    public void setApplyRemark(String applyRemark) { this.applyRemark = applyRemark; }
    public String getLeaderUsername() { return leaderUsername; }
    public void setLeaderUsername(String leaderUsername) { this.leaderUsername = leaderUsername; }
    public String getLeaderRealName() { return leaderRealName; }
    public void setLeaderRealName(String leaderRealName) { this.leaderRealName = leaderRealName; }
    public Integer getLeaderEnabled() { return leaderEnabled; }
    public void setLeaderEnabled(Integer leaderEnabled) { this.leaderEnabled = leaderEnabled; }
}
