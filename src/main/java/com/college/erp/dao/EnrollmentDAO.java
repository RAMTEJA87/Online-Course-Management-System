package com.college.erp.dao;

import com.college.erp.model.Enrollment;
import com.college.erp.model.enums.EnrollmentStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface EnrollmentDAO {
    long createEnrollment(Connection conn, Enrollment enrollment);
    Optional<Enrollment> findActiveByStudentAndSemester(Connection conn, long studentId, long semesterId);
    Optional<Enrollment> findActiveByStudentAndSemester(long studentId, long semesterId);
    List<Enrollment> findByStudent(long studentId);
    List<Enrollment> findActiveBySection(long sectionId);
    int countActiveBySectionForUpdate(Connection conn, long sectionId);
    int getSectionCapacityForUpdate(Connection conn, long sectionId);
    void updateStatus(Connection conn, long enrollmentId, EnrollmentStatus status);
}
