package com.college.erp.model;

import java.math.BigDecimal;

public class ExamSubject {
    private Long examSubjectId;
    private Long examId;
    private Long subjectId;
    private BigDecimal maxMarks;
    private BigDecimal passMarks;

    public ExamSubject() {}

    public ExamSubject(Long examSubjectId, Long examId, Long subjectId, BigDecimal maxMarks, BigDecimal passMarks) {
        this.examSubjectId = examSubjectId;
        this.examId = examId;
        this.subjectId = subjectId;
        this.maxMarks = maxMarks;
        this.passMarks = passMarks;
    }

    public Long getExamSubjectId() { return examSubjectId; }
    public void setExamSubjectId(Long examSubjectId) { this.examSubjectId = examSubjectId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public BigDecimal getMaxMarks() { return maxMarks; }
    public void setMaxMarks(BigDecimal maxMarks) { this.maxMarks = maxMarks; }
    public BigDecimal getPassMarks() { return passMarks; }
    public void setPassMarks(BigDecimal passMarks) { this.passMarks = passMarks; }
}
