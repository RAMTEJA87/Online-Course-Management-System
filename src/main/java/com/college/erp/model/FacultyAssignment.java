package com.college.erp.model;

public class FacultyAssignment {
    private Long assignmentId;
    private Long facultyId;
    private Long semesterId;
    private Long semesterSubjectId;
    private Long sectionId;

    public FacultyAssignment() {}

    public FacultyAssignment(Long assignmentId, Long facultyId, Long semesterId, Long semesterSubjectId, Long sectionId) {
        this.assignmentId = assignmentId;
        this.facultyId = facultyId;
        this.semesterId = semesterId;
        this.semesterSubjectId = semesterSubjectId;
        this.sectionId = sectionId;
    }

    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public Long getSemesterSubjectId() { return semesterSubjectId; }
    public void setSemesterSubjectId(Long semesterSubjectId) { this.semesterSubjectId = semesterSubjectId; }
    public Long getSectionId() { return sectionId; }
    public void setSectionId(Long sectionId) { this.sectionId = sectionId; }
}
