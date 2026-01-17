package com.college.erp.service;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.FeeDAO;
import com.college.erp.dao.StudentDAO;
import com.college.erp.exception.AuthorizationException;
import com.college.erp.exception.DatabaseException;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.ValidationException;
import com.college.erp.model.FeeStructure;
import com.college.erp.model.Payment;
import com.college.erp.model.Student;
import com.college.erp.model.StudentFeeInvoice;
import com.college.erp.model.User;
import com.college.erp.model.enums.InvoiceStatus;
import com.college.erp.model.enums.PaymentMethod;
import com.college.erp.model.enums.Role;
import com.college.erp.util.InputValidator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class FeeService {

    private final DBConnection dbConnection;
    private final FeeDAO feeDAO;
    private final StudentDAO studentDAO;
    private final AuthService authService;

    public FeeService(DBConnection dbConnection, FeeDAO feeDAO, StudentDAO studentDAO, AuthService authService) {
        this.dbConnection = dbConnection;
        this.feeDAO = feeDAO;
        this.studentDAO = studentDAO;
        this.authService = authService;
    }

    public long createFeeStructure(User actor, long courseId, long semesterId, String feeType,
                                   BigDecimal amount, LocalDate dueDate) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(courseId, "Course ID");
        InputValidator.requirePositiveId(semesterId, "Semester ID");
        InputValidator.requirePositiveAmount(amount, "Fee amount");
        if (dueDate == null) {
            throw new ValidationException("Due date is required.");
        }
        return feeDAO.createFeeStructure(new FeeStructure(
                null, courseId, semesterId, InputValidator.requireNonBlank(feeType, "Fee type"), amount, dueDate));
    }

    public long generateInvoice(User actor, long studentId, long feeStructureId, BigDecimal totalAmount) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(studentId, "Student ID");
        InputValidator.requirePositiveId(feeStructureId, "Fee Structure ID");
        InputValidator.requirePositiveAmount(totalAmount, "Total amount");
        return feeDAO.createInvoice(new StudentFeeInvoice(
                null, studentId, feeStructureId, totalAmount, BigDecimal.ZERO, InvoiceStatus.UNPAID));
    }

    public long recordPayment(User actor, long invoiceId, BigDecimal amount, PaymentMethod method, String txRef) {
        authService.requireRole(actor, Role.ADMIN);
        InputValidator.requirePositiveId(invoiceId, "Invoice ID");
        InputValidator.requirePositiveAmount(amount, "Payment amount");
        if (method == null) {
            throw new ValidationException("Payment method is required.");
        }

        String resolvedRef = resolveTransactionReference(method, txRef);

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                StudentFeeInvoice invoice = feeDAO.findInvoiceByIdForUpdate(conn, invoiceId)
                        .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));

                BigDecimal newPaid = invoice.getPaidAmount().add(amount);
                if (newPaid.compareTo(invoice.getTotalAmount()) > 0) {
                    throw new ValidationException("Payment exceeds pending balance. Pending: "
                            + invoice.getTotalAmount().subtract(invoice.getPaidAmount()));
                }

                InvoiceStatus newStatus = newPaid.compareTo(invoice.getTotalAmount()) == 0
                        ? InvoiceStatus.PAID
                        : InvoiceStatus.PARTIALLY_PAID;

                long paymentId = feeDAO.createPayment(conn, new Payment(
                        null, invoiceId, resolvedRef, amount, LocalDate.now(), method));
                feeDAO.updateInvoicePayment(conn, invoiceId, newPaid, newStatus);
                conn.commit();
                return paymentId;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DatabaseException("Failed to record payment.", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during payment recording.", e);
        }
    }

    public List<StudentFeeInvoice> getStudentInvoices(User actor, long studentId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        if (actor.getRole() == Role.STUDENT) {
            Student student = studentDAO.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
            if (!student.getUserId().equals(actor.getUserId())) {
                throw new AuthorizationException("Students can only view their own fee invoices.");
            }
        }
        return feeDAO.findInvoicesByStudent(studentId);
    }

    public List<Payment> getInvoicePayments(User actor, long invoiceId) {
        authService.requireRole(actor, Role.ADMIN, Role.STUDENT);
        return feeDAO.findPaymentsByInvoice(invoiceId);
    }

    private String resolveTransactionReference(PaymentMethod method, String txRef) {
        if (method == PaymentMethod.CASH && (txRef == null || txRef.isBlank())) {
            return "CASH-" + LocalDate.now() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        return InputValidator.requireNonBlank(txRef, "Transaction reference");
    }
}
