package com.college.erp.service;

import com.college.erp.dao.AcademicDAO;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.*;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;

import java.time.LocalDate;
import java.util.List;

public class AcademicService {

    private final AcademicDAO academicDAO;
    private final AuthService authService;

    public AcademicService(AcademicDAO academicDAO, AuthService authService) {
        this.academicDAO = academicDAO;
        this.authService = authService;
    }

    public long createDepartment(User actor, String code, String name) {
        authService.requireRole(actor, Role.ADMIN);
        return academicDAO.createDepartment(new Department(
                null,
                InputValidator.requireNonBlank(code, "Department code").toUpperCase(),
                InputValidator.requireNonBlank(name, "Department name")
        ));
    }

    public List<Department> listDepartments() {
        return academicDAO.findAllDepartments();
    }

    public long createCourse(User actor, long departmentId, String code, String name, int durationYears) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(departmentId, "Department ID");
        InputValidator.requireIntInRange(durationYears, 1, 10, "Duration years");
        return academicDAO.createCourse(new Course(
                null,
                departmentId,
                InputValidator.requireNonBlank(code, "Course code").toUpperCase(),
                InputValidator.requireNonBlank(name, "Course name"),
                durationYears
        ));
    }

    public List<Course> listCourses() {
        return academicDAO.findAllCourses();
    }

    public long createAcademicYear(User actor, String yearName, LocalDate startDate, LocalDate endDate, boolean isCurrent) {
        authService.requireRole(actor, Role.ADMIN);
        if (endDate == null || startDate == null || !endDate.isAfter(startDate)) {
            throw new ValidationException("End date must be after start date.");
        }
        return academicDAO.createAcademicYear(new AcademicYear(
                null,
                InputValidator.requireNonBlank(yearName, "Academic year name"),
                startDate,
                endDate,
                isCurrent
        ));
    }

    public List<AcademicYear> listAcademicYears() {
        return academicDAO.findAllAcademicYears();
    }

    public void setCurrentAcademicYear(User actor, long academicYearId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(academicYearId, "Academic year ID");
        academicDAO.setCurrentAcademicYear(academicYearId);
    }

    public long createSemester(User actor, long courseId, int semesterNumber, long academicYearId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(courseId, "Course ID");
        InputValidator.requireIntInRange(semesterNumber, 1, 16, "Semester number");
        InputValidator.requirePositiveId(academicYearId, "Academic year ID");
        return academicDAO.createSemester(new Semester(null, courseId, semesterNumber, academicYearId));
    }

    public List<Semester> listSemestersByCourse(long courseId) {
        return academicDAO.findSemestersByCourse(courseId);
    }

    public long createSection(User actor, long semesterId, String sectionName, int capacity) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        InputValidator.requireIntInRange(capacity, 1, 500, "Section capacity");
        return academicDAO.createSection(new Section(
                null,
                semesterId,
                InputValidator.requireNonBlank(sectionName, "Section name").toUpperCase(),
                capacity
        ));
    }

    public List<Section> listSectionsBySemester(long semesterId) {
        return academicDAO.findSectionsBySemester(semesterId);
    }

    public long createSubject(User actor, String code, String name, int credits) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requireIntInRange(credits, 1, 20, "Credits");
        return academicDAO.createSubject(new Subject(
                null,
                InputValidator.requireNonBlank(code, "Subject code").toUpperCase(),
                InputValidator.requireNonBlank(name, "Subject name"),
                credits
        ));
    }

    public List<Subject> listSubjects() {
        return academicDAO.findAllSubjects();
    }

    public long assignSubjectToSemester(User actor, long semesterId, long subjectId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        InputValidator.requirePositiveId(subjectId, "Subject ID");
        return academicDAO.assignSubjectToSemester(semesterId, subjectId);
    }

    public List<Subject> listSubjectsBySemester(long semesterId) {
        return academicDAO.findSubjectsBySemester(semesterId);
    }
}
