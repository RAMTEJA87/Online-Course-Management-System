package com.college.erp.model;

import com.college.erp.model.enums.AttendanceStatus;
import java.time.LocalDateTime;

public class AttendanceRecord {
    private Long recordId;
    private Long sessionId;
    private Long studentId;
    private AttendanceStatus status;
    private LocalDateTime markedAt;

    public AttendanceRecord() {}

    public AttendanceRecord(Long recordId, Long sessionId, Long studentId, AttendanceStatus status, LocalDateTime markedAt) {
        this.recordId = recordId;
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.status = status;
        this.markedAt = markedAt;
    }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public LocalDateTime getMarkedAt() { return markedAt; }
    public void setMarkedAt(LocalDateTime markedAt) { this.markedAt = markedAt; }
}
