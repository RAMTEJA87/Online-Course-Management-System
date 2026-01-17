package com.college.erp.model;

public class Faculty {
    private Long facultyId;
    private Long userId;
    private String employeeCode;
    private String fullName;
    private Long departmentId;
    private String designation;
    private String status;

    public Faculty() {}

    public Faculty(Long facultyId, Long userId, String employeeCode, String fullName, Long departmentId, String designation, String status) {
        this.facultyId = facultyId;
        this.userId = userId;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.departmentId = departmentId;
        this.designation = designation;
        this.status = status;
    }

    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
