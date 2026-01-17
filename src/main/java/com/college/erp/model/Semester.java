package com.college.erp.model;

public class Semester {
    private Long semesterId;
    private Long courseId;
    private int semesterNumber;
    private Long academicYearId;

    public Semester() {}

    public Semester(Long semesterId, Long courseId, int semesterNumber, Long academicYearId) {
        this.semesterId = semesterId;
        this.courseId = courseId;
        this.semesterNumber = semesterNumber;
        this.academicYearId = academicYearId;
    }

    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public int getSemesterNumber() { return semesterNumber; }
    public void setSemesterNumber(int semesterNumber) { this.semesterNumber = semesterNumber; }
    public Long getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Long academicYearId) { this.academicYearId = academicYearId; }
}
