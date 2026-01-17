package com.college.erp.dao;

import com.college.erp.model.*;

import java.util.List;
import java.util.Optional;

public interface AcademicDAO {
    long createDepartment(Department dept);
    List<Department> findAllDepartments();

    long createCourse(Course course);
    List<Course> findAllCourses();
    Optional<Course> findCourseById(long courseId);

    long createAcademicYear(AcademicYear year);
    List<AcademicYear> findAllAcademicYears();
    Optional<AcademicYear> findCurrentAcademicYear();
    void setCurrentAcademicYear(long academicYearId);

    long createSemester(Semester semester);
    List<Semester> findSemestersByCourse(long courseId);
    Optional<Semester> findSemesterById(long semesterId);

    long createSection(Section section);
    List<Section> findSectionsBySemester(long semesterId);
    Optional<Section> findSectionById(long sectionId);

    long createSubject(Subject subject);
    List<Subject> findAllSubjects();
    Optional<Subject> findSubjectById(long subjectId);

    long assignSubjectToSemester(long semesterId, long subjectId);
    List<Subject> findSubjectsBySemester(long semesterId);
    Optional<SemesterSubject> findSemesterSubjectById(long id);
}
