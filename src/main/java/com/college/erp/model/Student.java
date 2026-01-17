package com.college.erp.model;

public class Student {
    private Long studentId;
    private Long userId;
    private String rollNumber;
    private String fullName;
    private Long courseId;
    private int admissionYear;
    private String status;

    public Student() {}

    public Student(Long studentId, Long userId, String rollNumber, String fullName, Long courseId, int admissionYear, String status) {
        this.studentId = studentId;
        this.userId = userId;
        this.rollNumber = rollNumber;
        this.fullName = fullName;
        this.courseId = courseId;
        this.admissionYear = admissionYear;
        this.status = status;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public int getAdmissionYear() { return admissionYear; }
    public void setAdmissionYear(int admissionYear) { this.admissionYear = admissionYear; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
