package com.college.erp.model;

import java.time.LocalDate;

public class AttendanceSession {
    private Long sessionId;
    private Long assignmentId;
    private LocalDate attendanceDate;
    private int periodNumber;

    public AttendanceSession() {}

    public AttendanceSession(Long sessionId, Long assignmentId, LocalDate attendanceDate, int periodNumber) {
        this.sessionId = sessionId;
        this.assignmentId = assignmentId;
        this.attendanceDate = attendanceDate;
        this.periodNumber = periodNumber;
    }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }
    public int getPeriodNumber() { return periodNumber; }
    public void setPeriodNumber(int periodNumber) { this.periodNumber = periodNumber; }
}
