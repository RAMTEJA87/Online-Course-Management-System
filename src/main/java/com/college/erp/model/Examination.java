package com.college.erp.model;

public class Examination {
    private Long examId;
    private String examName;
    private String examType;
    private Long semesterId;

    public Examination() {}

    public Examination(Long examId, String examName, String examType, Long semesterId) {
        this.examId = examId;
        this.examName = examName;
        this.examType = examType;
        this.semesterId = semesterId;
    }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
}
