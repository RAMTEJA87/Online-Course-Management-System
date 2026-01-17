package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.ExaminationDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.ExamSubject;
import com.college.erp.model.Examination;
import com.college.erp.model.GradingScale;
import com.college.erp.model.Mark;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcExaminationDAO implements ExaminationDAO {

    private final DBConnection dbConnection;

    public JdbcExaminationDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createExamination(Examination exam) {
        String sql = "INSERT INTO examinations (exam_name, exam_type, semester_id) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exam.getExamName());
            ps.setString(2, exam.getExamType());
            ps.setLong(3, exam.getSemesterId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating examination failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create examination.", e);
        }
    }

    @Override
    public List<Examination> findExaminationsBySemester(long semesterId) {
        String sql = "SELECT exam_id, exam_name, exam_type, semester_id FROM examinations WHERE semester_id = ?";
        List<Examination> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Examination(
                            rs.getLong("exam_id"),
                            rs.getString("exam_name"),
                            rs.getString("exam_type"),
                            rs.getLong("semester_id")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list examinations.", e);
        }
    }

    @Override
    public long addExamSubject(ExamSubject examSubject) {
        String sql = "INSERT INTO exam_subjects (exam_id, subject_id, max_marks, pass_marks) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, examSubject.getExamId());
            ps.setLong(2, examSubject.getSubjectId());
            ps.setBigDecimal(3, examSubject.getMaxMarks());
            ps.setBigDecimal(4, examSubject.getPassMarks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Adding exam subject failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add exam subject.", e);
        }
    }

    @Override
    public List<ExamSubject> findExamSubjectsByExam(long examId) {
        String sql = "SELECT exam_subject_id, exam_id, subject_id, max_marks, pass_marks FROM exam_subjects WHERE exam_id = ?";
        List<ExamSubject> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapExamSubject(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list exam subjects.", e);
        }
    }

    @Override
    public Optional<ExamSubject> findExamSubjectById(long examSubjectId) {
        String sql = "SELECT exam_subject_id, exam_id, subject_id, max_marks, pass_marks FROM exam_subjects WHERE exam_subject_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, examSubjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapExamSubject(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find exam subject.", e);
        }
    }

    @Override
    public void saveOrUpdateMark(Mark mark) {
        String sql = "INSERT INTO marks (exam_subject_id, student_id, marks_obtained) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE marks_obtained = VALUES(marks_obtained)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, mark.getExamSubjectId());
            ps.setLong(2, mark.getStudentId());
            ps.setBigDecimal(3, mark.getMarksObtained());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save mark.", e);
        }
    }

    @Override
    public List<Mark> findMarksByStudentAndExam(long studentId, long examId) {
        String sql = "SELECT m.mark_id, m.exam_subject_id, m.student_id, m.marks_obtained " +
                     "FROM marks m JOIN exam_subjects es ON m.exam_subject_id = es.exam_subject_id " +
                     "WHERE m.student_id = ? AND es.exam_id = ?";
        List<Mark> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Mark(
                            rs.getLong("mark_id"),
                            rs.getLong("exam_subject_id"),
                            rs.getLong("student_id"),
                            rs.getBigDecimal("marks_obtained")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list marks.", e);
        }
    }

    @Override
    public List<GradingScale> findAllGradingScales() {
        String sql = "SELECT grade_id, grade, minimum_percentage, grade_points FROM grading_scales ORDER BY minimum_percentage DESC";
        List<GradingScale> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new GradingScale(
                        rs.getLong("grade_id"),
                        rs.getString("grade"),
                        rs.getBigDecimal("minimum_percentage"),
                        rs.getBigDecimal("grade_points")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load grading scales.", e);
        }
    }

    private ExamSubject mapExamSubject(ResultSet rs) throws SQLException {
        return new ExamSubject(
                rs.getLong("exam_subject_id"),
                rs.getLong("exam_id"),
                rs.getLong("subject_id"),
                rs.getBigDecimal("max_marks"),
                rs.getBigDecimal("pass_marks")
        );
    }
}
