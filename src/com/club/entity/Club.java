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
}
