package com.college.erp.dao.impl;

import com.college.erp.config.DBConnection;
import com.college.erp.dao.TimetableDAO;
import com.college.erp.exception.DatabaseException;
import com.college.erp.model.Classroom;
import com.college.erp.model.TimetableSlot;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTimetableDAO implements TimetableDAO {

    private final DBConnection dbConnection;

    public JdbcTimetableDAO(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public long createClassroom(Classroom classroom) {
        String sql = "INSERT INTO classrooms (room_number, building, capacity) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, classroom.getRoomNumber());
            ps.setString(2, classroom.getBuilding());
            ps.setInt(3, classroom.getCapacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating classroom failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create classroom.", e);
        }
    }

    @Override
    public List<Classroom> findAllClassrooms() {
        String sql = "SELECT classroom_id, room_number, building, capacity FROM classrooms ORDER BY room_number";
        List<Classroom> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClassroom(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list classrooms.", e);
        }
    }

    @Override
    public Optional<Classroom> findClassroomById(long classroomId) {
        String sql = "SELECT classroom_id, room_number, building, capacity FROM classrooms WHERE classroom_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, classroomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapClassroom(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find classroom.", e);
        }
    }

    @Override
    public long createSlot(Connection conn, TimetableSlot slot) {
        String sql = "INSERT INTO timetable_slots (assignment_id, classroom_id, day_of_week, start_time, end_time) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, slot.getAssignmentId());
            ps.setLong(2, slot.getClassroomId());
            ps.setString(3, slot.getDayOfWeek().name());
            ps.setTime(4, Time.valueOf(slot.getStartTime()));
            ps.setTime(5, Time.valueOf(slot.getEndTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DatabaseException("Creating timetable slot failed, no ID obtained.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create timetable slot.", e);
        }
    }

    @Override
    public boolean hasClassroomConflict(Connection conn, long classroomId, DayOfWeek day, LocalTime start, LocalTime end) {
        String sql = "SELECT COUNT(*) FROM timetable_slots " +
                     "WHERE classroom_id = ? AND day_of_week = ? AND start_time < ? AND end_time > ?";
        return checkConflict(conn, sql, classroomId, day, start, end);
    }

    @Override
    public boolean hasFacultyConflict(Connection conn, long facultyId, DayOfWeek day, LocalTime start, LocalTime end) {
        String sql = "SELECT COUNT(*) FROM timetable_slots ts " +
                     "JOIN faculty_assignments fa ON ts.assignment_id = fa.assignment_id " +
                     "WHERE fa.faculty_id = ? AND ts.day_of_week = ? AND ts.start_time < ? AND ts.end_time > ?";
        return checkConflict(conn, sql, facultyId, day, start, end);
    }

    @Override
    public boolean hasSectionConflict(Connection conn, long sectionId, DayOfWeek day, LocalTime start, LocalTime end) {
        String sql = "SELECT COUNT(*) FROM timetable_slots ts " +
                     "JOIN faculty_assignments fa ON ts.assignment_id = fa.assignment_id " +
                     "WHERE fa.section_id = ? AND ts.day_of_week = ? AND ts.start_time < ? AND ts.end_time > ?";
        return checkConflict(conn, sql, sectionId, day, start, end);
    }

    @Override
    public List<TimetableSlot> findSlotsBySection(long sectionId) {
        String sql = "SELECT ts.slot_id, ts.assignment_id, ts.classroom_id, ts.day_of_week, ts.start_time, ts.end_time " +
                     "FROM timetable_slots ts JOIN faculty_assignments fa ON ts.assignment_id = fa.assignment_id " +
                     "WHERE fa.section_id = ? ORDER BY FIELD(ts.day_of_week,'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY'), ts.start_time";
        return findSlotsByParam(sql, sectionId);
    }

    @Override
    public List<TimetableSlot> findSlotsByFaculty(long facultyId) {
        String sql = "SELECT ts.slot_id, ts.assignment_id, ts.classroom_id, ts.day_of_week, ts.start_time, ts.end_time " +
                     "FROM timetable_slots ts JOIN faculty_assignments fa ON ts.assignment_id = fa.assignment_id " +
                     "WHERE fa.faculty_id = ? ORDER BY FIELD(ts.day_of_week,'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY'), ts.start_time";
        return findSlotsByParam(sql, facultyId);
    }

    private boolean checkConflict(Connection conn, String sql, long id, DayOfWeek day, LocalTime start, LocalTime end) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setString(2, day.name());
            ps.setTime(3, Time.valueOf(end));
            ps.setTime(4, Time.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check timetable conflict.", e);
        }
    }

    private List<TimetableSlot> findSlotsByParam(String sql, long id) {
        List<TimetableSlot> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TimetableSlot(
                            rs.getLong("slot_id"),
                            rs.getLong("assignment_id"),
                            rs.getLong("classroom_id"),
                            DayOfWeek.valueOf(rs.getString("day_of_week")),
                            rs.getTime("start_time").toLocalTime(),
                            rs.getTime("end_time").toLocalTime()
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list timetable slots.", e);
        }
    }

    private Classroom mapClassroom(ResultSet rs) throws SQLException {
        return new Classroom(
                rs.getLong("classroom_id"),
                rs.getString("room_number"),
                rs.getString("building"),
                rs.getInt("capacity")
        );
    }
}
