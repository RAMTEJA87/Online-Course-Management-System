package com.college.erp.model;

public class Subject {
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private int credits;

    public Subject() {}

    public Subject(Long subjectId, String subjectCode, String subjectName, int credits) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.credits = credits;
    }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
}
