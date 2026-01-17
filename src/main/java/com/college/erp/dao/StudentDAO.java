package com.college.erp.dao;

import com.college.erp.model.Student;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentDAO {
    long createStudent(Connection conn, Student student);
    Optional<Student> findById(long studentId);
    Optional<Student> findByUserId(long userId);
    Optional<Student> findByRollNumber(String rollNumber);
    List<Student> findAll();
    void updateStatus(long studentId, String status);
}
