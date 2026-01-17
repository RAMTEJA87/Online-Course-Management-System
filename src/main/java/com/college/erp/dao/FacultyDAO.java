package com.college.erp.dao;

import com.college.erp.model.Faculty;
import com.college.erp.model.FacultyAssignment;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface FacultyDAO {
    long createFaculty(Connection conn, Faculty faculty);
    Optional<Faculty> findById(long facultyId);
    Optional<Faculty> findByUserId(long userId);
    List<Faculty> findAll();
    long createAssignment(FacultyAssignment assignment);
    List<FacultyAssignment> findAssignmentsByFaculty(long facultyId);
    Optional<FacultyAssignment> findAssignmentById(long assignmentId);
}
