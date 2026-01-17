package com.college.erp.model;

import com.college.erp.model.enums.EnrollmentStatus;
import java.time.LocalDate;

public class Enrollment {
    private Long enrollmentId;
    private Long studentId;
    private Long semesterId;
    private Long sectionId;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;

    public Enrollment() {}

    public Enrollment(Long enrollmentId, Long studentId, Long semesterId, Long sectionId, LocalDate enrollmentDate, EnrollmentStatus status) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.semesterId = semesterId;
        this.sectionId = sectionId;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
    }

    public Long getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public Long getSectionId() { return sectionId; }
    public void setSectionId(Long sectionId) { this.sectionId = sectionId; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
}
