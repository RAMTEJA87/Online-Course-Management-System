package com.college.erp.dao;

import com.college.erp.model.FeeStructure;
import com.college.erp.model.Payment;
import com.college.erp.model.StudentFeeInvoice;
import com.college.erp.model.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface FeeDAO {
    long createFeeStructure(FeeStructure feeStructure);
    List<FeeStructure> findAllFeeStructures();
    long createInvoice(StudentFeeInvoice invoice);
    Optional<StudentFeeInvoice> findInvoiceByIdForUpdate(Connection conn, long invoiceId);
    List<StudentFeeInvoice> findInvoicesByStudent(long studentId);
    void updateInvoicePayment(Connection conn, long invoiceId, BigDecimal newPaidAmount, InvoiceStatus newStatus);
    long createPayment(Connection conn, Payment payment);
    List<Payment> findPaymentsByInvoice(long invoiceId);
}
