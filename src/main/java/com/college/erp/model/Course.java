package com.college.erp.model;

public class Course {
    private Long courseId;
    private Long departmentId;
    private String courseCode;
    private String courseName;
    private int durationYears;

    public Course() {}

    public Course(Long courseId, Long departmentId, String courseCode, String courseName, int durationYears) {
        this.courseId = courseId;
        this.departmentId = departmentId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.durationYears = durationYears;
    }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public int getDurationYears() { return durationYears; }
    public void setDurationYears(int durationYears) { this.durationYears = durationYears; }
}
