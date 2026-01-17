package com.college.erp.model;

import java.time.LocalDateTime;

public class ActivityLog {
    private Long logId;
    private Long userId;
    private String action;
    private String module;
    private LocalDateTime actionTime;
    private String details;

    public ActivityLog() {}

    public ActivityLog(Long logId, Long userId, String action, String module, LocalDateTime actionTime, String details) {
        this.logId = logId;
        this.userId = userId;
        this.action = action;
        this.module = module;
        this.actionTime = actionTime;
        this.details = details;
    }

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public LocalDateTime getActionTime() { return actionTime; }
    public void setActionTime(LocalDateTime actionTime) { this.actionTime = actionTime; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
