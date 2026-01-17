package com.college.erp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FeeStructure {
    private Long feeStructureId;
    private Long courseId;
    private Long semesterId;
    private String feeType;
    private BigDecimal amount;
    private LocalDate dueDate;

    public FeeStructure() {}

    public FeeStructure(Long feeStructureId, Long courseId, Long semesterId, String feeType, BigDecimal amount, LocalDate dueDate) {
        this.feeStructureId = feeStructureId;
        this.courseId = courseId;
        this.semesterId = semesterId;
        this.feeType = feeType;
        this.amount = amount;
        this.dueDate = dueDate;
    }

    public Long getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(Long feeStructureId) { this.feeStructureId = feeStructureId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public String getFeeType() { return feeType; }
    public void setFeeType(String feeType) { this.feeType = feeType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
