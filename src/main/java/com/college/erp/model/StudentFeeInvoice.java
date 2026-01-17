package com.college.erp.model;

import com.college.erp.model.enums.InvoiceStatus;
import java.math.BigDecimal;

public class StudentFeeInvoice {
    private Long invoiceId;
    private Long studentId;
    private Long feeStructureId;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private InvoiceStatus status;

    public StudentFeeInvoice() {}

    public StudentFeeInvoice(Long invoiceId, Long studentId, Long feeStructureId, BigDecimal totalAmount, BigDecimal paidAmount, InvoiceStatus status) {
        this.invoiceId = invoiceId;
        this.studentId = studentId;
        this.feeStructureId = feeStructureId;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.status = status;
    }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getFeeStructureId() { return feeStructureId; }
    public void setFeeStructureId(Long feeStructureId) { this.feeStructureId = feeStructureId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
}
