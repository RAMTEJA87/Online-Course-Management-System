package com.college.erp.model;

import com.college.erp.model.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {
    private Long paymentId;
    private Long invoiceId;
    private String transactionReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private PaymentMethod paymentMethod;

    public Payment() {}

    public Payment(Long paymentId, Long invoiceId, String transactionReference, BigDecimal amount, LocalDate paymentDate, PaymentMethod paymentMethod) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.transactionReference = transactionReference;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}
