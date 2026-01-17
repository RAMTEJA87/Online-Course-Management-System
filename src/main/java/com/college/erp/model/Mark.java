package com.college.erp.model;

import java.math.BigDecimal;

public class Mark {
    private Long markId;
    private Long examSubjectId;
    private Long studentId;
    private BigDecimal marksObtained;

    public Mark() {}

    public Mark(Long markId, Long examSubjectId, Long studentId, BigDecimal marksObtained) {
        this.markId = markId;
        this.examSubjectId = examSubjectId;
        this.studentId = studentId;
        this.marksObtained = marksObtained;
    }

    public Long getMarkId() { return markId; }
    public void setMarkId(Long markId) { this.markId = markId; }
    public Long getExamSubjectId() { return examSubjectId; }
    public void setExamSubjectId(Long examSubjectId) { this.examSubjectId = examSubjectId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public BigDecimal getMarksObtained() { return marksObtained; }
    public void setMarksObtained(BigDecimal marksObtained) { this.marksObtained = marksObtained; }
}
