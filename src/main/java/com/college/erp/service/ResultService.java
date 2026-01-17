package com.college.erp.service;

import com.college.erp.dao.AcademicDAO;
import com.college.erp.dao.ExaminationDAO;
import com.college.erp.dao.StudentDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.*;
import com.college.erp.model.enums.Role;
import com.college.erp.service.grading.GradingStrategy;
import com.college.erp.util.InputValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ResultService {

    private final ExaminationDAO examinationDAO;
    private final AcademicDAO academicDAO;
    private final StudentDAO studentDAO;
    private final GradingStrategy gradingStrategy;
    private final AuthService authService;

    public ResultService(ExaminationDAO examinationDAO, AcademicDAO academicDAO, StudentDAO studentDAO,
                         GradingStrategy gradingStrategy, AuthService authService) {
        this.examinationDAO = examinationDAO;
        this.academicDAO = academicDAO;
        this.studentDAO = studentDAO;
        this.gradingStrategy = gradingStrategy;
        this.authService = authService;
    }

    public long createExamination(User actor, String examName, String examType, long semesterId) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        return examinationDAO.createExamination(new Examination(
                null,
                InputValidator.requireNonBlank(examName, "Exam name"),
                InputValidator.requireNonBlank(examType, "Exam type"),
                semesterId
        ));
    }

    public long addExamSubject(User actor, long examId, long subjectId, BigDecimal maxMarks, BigDecimal passMarks) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(examId, "Exam ID");
        InputValidator.requirePositiveId(subjectId, "Subject ID");
        InputValidator.requirePositiveAmount(maxMarks, "Max marks");
        if (passMarks == null || passMarks.compareTo(BigDecimal.ZERO) < 0 || passMarks.compareTo(maxMarks) > 0) {
            throw new ValidationException("Pass marks must be between 0 and max marks.");
        }
        return examinationDAO.addExamSubject(new ExamSubject(null, examId, subjectId, maxMarks, passMarks));
    }

    public void enterMark(User actor, long examSubjectId, long studentId, BigDecimal marksObtained) {
        authService.requireRole(actor, Role.ADMIN, Role.FACULTY);
        InputValidator.requirePositiveId(examSubjectId, "Exam Subject ID");
        InputValidator.requirePositiveId(studentId, "Student ID");

        ExamSubject examSubject = examinationDAO.findExamSubjectById(examSubjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam subject not found: " + examSubjectId));
        InputValidator.requireAmountInRange(marksObtained, BigDecimal.ZERO, examSubject.getMaxMarks(), "Marks obtained");

        examinationDAO.saveOrUpdateMark(new Mark(null, examSubjectId, studentId, marksObtained));
    }

    public BigDecimal calculateSGPA(User actor, long studentId, long examId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        if (actor.getRole() == Role.STUDENT) {
            Student student = studentDAO.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
            if (!student.getUserId().equals(actor.getUserId())) {
                throw new AuthorizationException("Students can only view their own results.");
            }
        }

        List<ExamSubject> examSubjects = examinationDAO.findExamSubjectsByExam(examId);
        if (examSubjects.isEmpty()) {
            return null;
        }
        List<Mark> marks = examinationDAO.findMarksByStudentAndExam(studentId, examId);
        Map<Long, Mark> markByExamSubject = marks.stream()
                .collect(Collectors.toMap(Mark::getExamSubjectId, m -> m));

        // Do not compute final SGPA from incomplete/unpublished exam data
        if (markByExamSubject.size() < examSubjects.size()) {
            return null;
        }

        List<GradingScale> scales = examinationDAO.findAllGradingScales();
        return computeWeightedGPA(examSubjects, markByExamSubject, scales);
    }

    public BigDecimal computeWeightedGPA(List<ExamSubject> examSubjects, Map<Long, Mark> markByExamSubject,
                                         List<GradingScale> scales) {
        BigDecimal totalWeightedPoints = BigDecimal.ZERO;
        int totalCredits = 0;

        for (ExamSubject es : examSubjects) {
            Mark mark = markByExamSubject.get(es.getExamSubjectId());
            if (mark == null) {
                return null;
            }
            Subject subject = academicDAO.findSubjectById(es.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + es.getSubjectId()));
            GradingScale grade = gradingStrategy.resolveGrade(
                    mark.getMarksObtained(), es.getMaxMarks(), es.getPassMarks(), scales);

            totalWeightedPoints = totalWeightedPoints.add(
                    grade.getGradePoints().multiply(BigDecimal.valueOf(subject.getCredits())));
            totalCredits += subject.getCredits();
        }

        if (totalCredits == 0) {
            return null;
        }
        return totalWeightedPoints.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP);
    }
}
