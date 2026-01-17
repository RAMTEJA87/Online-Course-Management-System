package com.college.erp.model;

import java.math.BigDecimal;

public class GradingScale {
    private Long gradeId;
    private String grade;
    private BigDecimal minimumPercentage;
    private BigDecimal gradePoints;

    public GradingScale() {}

    public GradingScale(Long gradeId, String grade, BigDecimal minimumPercentage, BigDecimal gradePoints) {
        this.gradeId = gradeId;
        this.grade = grade;
        this.minimumPercentage = minimumPercentage;
        this.gradePoints = gradePoints;
    }

    public Long getGradeId() { return gradeId; }
    public void setGradeId(Long gradeId) { this.gradeId = gradeId; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public BigDecimal getMinimumPercentage() { return minimumPercentage; }
    public void setMinimumPercentage(BigDecimal minimumPercentage) { this.minimumPercentage = minimumPercentage; }
    public BigDecimal getGradePoints() { return gradePoints; }
    public void setGradePoints(BigDecimal gradePoints) { this.gradePoints = gradePoints; }
}
