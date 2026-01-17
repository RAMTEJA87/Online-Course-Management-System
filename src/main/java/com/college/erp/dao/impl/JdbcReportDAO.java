package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.ReportDAO;
import com.college.erp.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcReportDAO implements ReportDAO {

    private final DBConnection dbConnection;

    public JdbcReportDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<String[]> getStudentListReport() {
        String sql = "SELECT s.roll_number, s.full_name, c.course_code, s.admission_year, s.status " +
                     "FROM students s JOIN courses c ON s.course_id = c.course_id ORDER BY s.roll_number";
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Roll Number", "Full Name", "Course", "Admission Year", "Status"});
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("roll_number"),
                        rs.getString("full_name"),
                        rs.getString("course_code"),
                        String.valueOf(rs.getInt("admission_year")),
                        rs.getString("status")
                });
            }
            return rows;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to generate student list report.", e);
        }
    }

    @Override
    public List<String[]> getSectionRosterReport(long sectionId) {
        String sql = "SELECT s.roll_number, s.full_name, e.enrollment_date, e.status " +
                     "FROM enrollments e JOIN students s ON e.student_id = s.student_id " +
                     "WHERE e.section_id = ? AND e.status = 'ACTIVE' ORDER BY s.roll_number";
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Roll Number", "Full Name", "Enrollment Date", "Status"});
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("roll_number"),
                            rs.getString("full_name"),
                            rs.getDate("enrollment_date").toString(),
                            rs.getString("status")
                    });
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to generate section roster report.", e);
        }
    }

    @Override
    public List<String[]> getFeeBalancesReport() {
        String sql = "SELECT s.roll_number, s.full_name, fs.fee_type, i.total_amount, i.paid_amount, " +
                     "(i.total_amount - i.paid_amount) AS pending_amount, i.status " +
                     "FROM student_fee_invoices i " +
                     "JOIN students s ON i.student_id = s.student_id " +
                     "JOIN fee_structures fs ON i.fee_structure_id = fs.fee_structure_id " +
                     "ORDER BY s.roll_number";
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Roll Number", "Full Name", "Fee Type", "Total", "Paid", "Pending", "Status"});
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("roll_number"),
                        rs.getString("full_name"),
                        rs.getString("fee_type"),
                        rs.getBigDecimal("total_amount").toPlainString(),
                        rs.getBigDecimal("paid_amount").toPlainString(),
                        rs.getBigDecimal("pending_amount").toPlainString(),
                        rs.getString("status")
                });
            }
            return rows;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to generate fee balances report.", e);
        }
    }
}
