package com.club.entity;

public class Club {
    private Integer id;
    private String name;
    private String description;
    private Integer leaderId;
    private Integer publishPermission;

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
}
