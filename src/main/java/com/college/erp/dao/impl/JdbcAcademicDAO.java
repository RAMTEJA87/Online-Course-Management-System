package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.AcademicDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcAcademicDAO implements AcademicDAO {

    private final DBConnection dbConnection;

    public JdbcAcademicDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createDepartment(Department dept) {
        String sql = "INSERT INTO departments (department_code, department_name) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dept.getDepartmentCode());
            ps.setString(2, dept.getDepartmentName());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create department.", e);
        }
    }

    @Override
    public List<Department> findAllDepartments() {
        String sql = "SELECT department_id, department_code, department_name FROM departments ORDER BY department_code";
        List<Department> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(
                        rs.getLong("department_id"),
                        rs.getString("department_code"),
                        rs.getString("department_name")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list departments.", e);
        }
    }

    @Override
    public long createCourse(Course course) {
        String sql = "INSERT INTO courses (department_id, course_code, course_name, duration_years) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, course.getDepartmentId());
            ps.setString(2, course.getCourseCode());
            ps.setString(3, course.getCourseName());
            ps.setInt(4, course.getDurationYears());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create course.", e);
        }
    }

    @Override
    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, department_id, course_code, course_name, duration_years FROM courses ORDER BY course_code";
        List<Course> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapCourse(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list courses.", e);
        }
    }

    @Override
    public Optional<Course> findCourseById(long courseId) {
        String sql = "SELECT course_id, department_id, course_code, course_name, duration_years FROM courses WHERE course_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapCourse(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find course.", e);
        }
    }

    @Override
    public long createAcademicYear(AcademicYear year) {
        String sql = "INSERT INTO academic_years (year_name, start_date, end_date, is_current) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, year.getYearName());
            ps.setDate(2, Date.valueOf(year.getStartDate()));
            ps.setDate(3, Date.valueOf(year.getEndDate()));
            ps.setBoolean(4, year.isCurrent());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create academic year.", e);
        }
    }

    @Override
    public List<AcademicYear> findAllAcademicYears() {
        String sql = "SELECT academic_year_id, year_name, start_date, end_date, is_current FROM academic_years ORDER BY start_date DESC";
        List<AcademicYear> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapAcademicYear(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list academic years.", e);
        }
    }

    @Override
    public Optional<AcademicYear> findCurrentAcademicYear() {
        String sql = "SELECT academic_year_id, year_name, start_date, end_date, is_current FROM academic_years WHERE is_current = TRUE";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapAcademicYear(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find current academic year.", e);
        }
    }

    @Override
    public void setCurrentAcademicYear(long academicYearId) {
        String clearSql = "UPDATE academic_years SET is_current = FALSE WHERE is_current = TRUE";
        String setSql = "UPDATE academic_years SET is_current = TRUE WHERE academic_year_id = ?";
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(clearSql);
                 PreparedStatement ps2 = conn.prepareStatement(setSql)) {
                ps1.executeUpdate();
                ps2.setLong(1, academicYearId);
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to set current academic year.", e);
        }
    }

    @Override
    public long createSemester(Semester semester) {
        String sql = "INSERT INTO semesters (course_id, semester_number, academic_year_id) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, semester.getCourseId());
            ps.setInt(2, semester.getSemesterNumber());
            ps.setLong(3, semester.getAcademicYearId());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create semester.", e);
        }
    }

    @Override
    public List<Semester> findSemestersByCourse(long courseId) {
        String sql = "SELECT semester_id, course_id, semester_number, academic_year_id FROM semesters WHERE course_id = ? ORDER BY semester_number";
        List<Semester> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSemester(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list semesters.", e);
        }
    }

    @Override
    public Optional<Semester> findSemesterById(long semesterId) {
        String sql = "SELECT semester_id, course_id, semester_number, academic_year_id FROM semesters WHERE semester_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSemester(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find semester.", e);
        }
    }

    @Override
    public long createSection(Section section) {
        String sql = "INSERT INTO sections (semester_id, section_name, capacity) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, section.getSemesterId());
            ps.setString(2, section.getSectionName());
            ps.setInt(3, section.getCapacity());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create section.", e);
        }
    }

    @Override
    public List<Section> findSectionsBySemester(long semesterId) {
        String sql = "SELECT section_id, semester_id, section_name, capacity FROM sections WHERE semester_id = ? ORDER BY section_name";
        List<Section> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSection(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list sections.", e);
        }
    }

    @Override
    public Optional<Section> findSectionById(long sectionId) {
        String sql = "SELECT section_id, semester_id, section_name, capacity FROM sections WHERE section_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSection(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find section.", e);
        }
    }

    @Override
    public long createSubject(Subject subject) {
        String sql = "INSERT INTO subjects (subject_code, subject_name, credits) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getCredits());
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create subject.", e);
        }
    }

    @Override
    public List<Subject> findAllSubjects() {
        String sql = "SELECT subject_id, subject_code, subject_name, credits FROM subjects ORDER BY subject_code";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapSubject(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list subjects.", e);
        }
    }

    @Override
    public Optional<Subject> findSubjectById(long subjectId) {
        String sql = "SELECT subject_id, subject_code, subject_name, credits FROM subjects WHERE subject_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSubject(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find subject.", e);
        }
    }

    @Override
    public long assignSubjectToSemester(long semesterId, long subjectId) {
        String sql = "INSERT INTO semester_subjects (semester_id, subject_id) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, semesterId);
            ps.setLong(2, subjectId);
            ps.executeUpdate();
            return getGeneratedId(ps);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to assign subject to semester.", e);
        }
    }

    @Override
    public List<Subject> findSubjectsBySemester(long semesterId) {
        String sql = "SELECT s.subject_id, s.subject_code, s.subject_name, s.credits " +
                     "FROM subjects s JOIN semester_subjects ss ON s.subject_id = ss.subject_id " +
                     "WHERE ss.semester_id = ? ORDER BY s.subject_code";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSubject(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list subjects for semester.", e);
        }
    }

    @Override
    public Optional<SemesterSubject> findSemesterSubjectById(long id) {
        String sql = "SELECT id, semester_id, subject_id FROM semester_subjects WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new SemesterSubject(
                            rs.getLong("id"),
                            rs.getLong("semester_id"),
                            rs.getLong("subject_id")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find semester subject.", e);
        }
    }

    private long getGeneratedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            throw new DatabaseException("Insert succeeded but no generated key was returned.");
        }
    }

    private Course mapCourse(ResultSet rs) throws SQLException {
        return new Course(rs.getLong("course_id"), rs.getLong("department_id"),
                rs.getString("course_code"), rs.getString("course_name"), rs.getInt("duration_years"));
    }

    private AcademicYear mapAcademicYear(ResultSet rs) throws SQLException {
        return new AcademicYear(rs.getLong("academic_year_id"), rs.getString("year_name"),
                rs.getDate("start_date").toLocalDate(), rs.getDate("end_date").toLocalDate(),
                rs.getBoolean("is_current"));
    }

    private Semester mapSemester(ResultSet rs) throws SQLException {
        return new Semester(rs.getLong("semester_id"), rs.getLong("course_id"),
                rs.getInt("semester_number"), rs.getLong("academic_year_id"));
    }

    private Section mapSection(ResultSet rs) throws SQLException {
        return new Section(rs.getLong("section_id"), rs.getLong("semester_id"),
                rs.getString("section_name"), rs.getInt("capacity"));
    }

    private Subject mapSubject(ResultSet rs) throws SQLException {
        return new Subject(rs.getLong("subject_id"), rs.getString("subject_code"),
                rs.getString("subject_name"), rs.getInt("credits"));
    }
}
