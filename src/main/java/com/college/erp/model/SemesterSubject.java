package com.college.erp.model;

public class SemesterSubject {
    private Long id;
    private Long semesterId;
    private Long subjectId;

    public SemesterSubject() {}

    public SemesterSubject(Long id, Long semesterId, Long subjectId) {
        this.id = id;
        this.semesterId = semesterId;
        this.subjectId = subjectId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
}
