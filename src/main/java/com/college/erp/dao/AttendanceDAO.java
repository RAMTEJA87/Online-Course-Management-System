package com.college.erp.dao;

import com.college.erp.model.AttendanceRecord;
import com.college.erp.model.AttendanceSession;

import java.util.List;
import java.util.Optional;

public interface AttendanceDAO {
    long createSession(AttendanceSession session);
    Optional<AttendanceSession> findSessionById(long sessionId);
    List<AttendanceSession> findSessionsByAssignment(long assignmentId);
    void saveOrUpdateRecord(AttendanceRecord record);
    List<AttendanceRecord> findRecordsBySession(long sessionId);
    List<AttendanceRecord> findRecordsByStudent(long studentId);
}
