package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.FeeDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.FeeStructure;
import com.college.erp.model.Payment;
import com.college.erp.model.StudentFeeInvoice;
import com.college.erp.model.enums.InvoiceStatus;
import com.college.erp.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcFeeDAO implements FeeDAO {

    private final DBConnection dbConnection;

    public JdbcFeeDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createFeeStructure(FeeStructure feeStructure) {
        String sql = "INSERT INTO fee_structures (course_id, semester_id, fee_type, amount, due_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, feeStructure.getCourseId());
            ps.setLong(2, feeStructure.getSemesterId());
            ps.setString(3, feeStructure.getFeeType());
            ps.setBigDecimal(4, feeStructure.getAmount());
            ps.setDate(5, Date.valueOf(feeStructure.getDueDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating fee structure failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create fee structure.", e);
        }
    }

    @Override
    public List<FeeStructure> findAllFeeStructures() {
        String sql = "SELECT fee_structure_id, course_id, semester_id, fee_type, amount, due_date FROM fee_structures ORDER BY due_date";
        List<FeeStructure> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new FeeStructure(
                        rs.getLong("fee_structure_id"),
                        rs.getLong("course_id"),
                        rs.getLong("semester_id"),
                        rs.getString("fee_type"),
                        rs.getBigDecimal("amount"),
                        rs.getDate("due_date").toLocalDate()
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list fee structures.", e);
        }
    }

    @Override
    public long createInvoice(StudentFeeInvoice invoice) {
        String sql = "INSERT INTO student_fee_invoices (student_id, fee_structure_id, total_amount, paid_amount, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, invoice.getStudentId());
            ps.setLong(2, invoice.getFeeStructureId());
            ps.setBigDecimal(3, invoice.getTotalAmount());
            ps.setBigDecimal(4, invoice.getPaidAmount());
            ps.setString(5, invoice.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating invoice failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create student fee invoice.", e);
        }
    }

    @Override
    public Optional<StudentFeeInvoice> findInvoiceByIdForUpdate(Connection conn, long invoiceId) {
        String sql = "SELECT invoice_id, student_id, fee_structure_id, total_amount, paid_amount, status " +
                     "FROM student_fee_invoices WHERE invoice_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapInvoice(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to lock invoice.", e);
        }
    }

    @Override
    public List<StudentFeeInvoice> findInvoicesByStudent(long studentId) {
        String sql = "SELECT invoice_id, student_id, fee_structure_id, total_amount, paid_amount, status " +
                     "FROM student_fee_invoices WHERE student_id = ? ORDER BY invoice_id";
        List<StudentFeeInvoice> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapInvoice(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list student invoices.", e);
        }
    }

    @Override
    public void updateInvoicePayment(Connection conn, long invoiceId, BigDecimal newPaidAmount, InvoiceStatus newStatus) {
        String sql = "UPDATE student_fee_invoices SET paid_amount = ?, status = ? WHERE invoice_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newPaidAmount);
            ps.setString(2, newStatus.name());
            ps.setLong(3, invoiceId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update invoice payment.", e);
        }
    }

    @Override
    public long createPayment(Connection conn, Payment payment) {
        String sql = "INSERT INTO payments (invoice_id, transaction_reference, amount, payment_date, payment_method) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, payment.getInvoiceId());
            ps.setString(2, payment.getTransactionReference());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setDate(4, Date.valueOf(payment.getPaymentDate()));
            ps.setString(5, payment.getPaymentMethod().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating payment failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to record payment.", e);
        }
    }

    @Override
    public List<Payment> findPaymentsByInvoice(long invoiceId) {
        String sql = "SELECT payment_id, invoice_id, transaction_reference, amount, payment_date, payment_method " +
                     "FROM payments WHERE invoice_id = ? ORDER BY payment_date DESC, payment_id DESC";
        List<Payment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Payment(
                            rs.getLong("payment_id"),
                            rs.getLong("invoice_id"),
                            rs.getString("transaction_reference"),
                            rs.getBigDecimal("amount"),
                            rs.getDate("payment_date").toLocalDate(),
                            PaymentMethod.valueOf(rs.getString("payment_method"))
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list payments.", e);
        }
    }

    private StudentFeeInvoice mapInvoice(ResultSet rs) throws SQLException {
        return new StudentFeeInvoice(
                rs.getLong("invoice_id"),
                rs.getLong("student_id"),
                rs.getLong("fee_structure_id"),
                rs.getBigDecimal("total_amount"),
                rs.getBigDecimal("paid_amount"),
                InvoiceStatus.valueOf(rs.getString("status"))
        );
    }
}
