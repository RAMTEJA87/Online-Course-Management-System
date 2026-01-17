package com.college.erp.dao;

import com.college.erp.model.Classroom;
import com.college.erp.model.TimetableSlot;

import java.sql.Connection;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TimetableDAO {
    long createClassroom(Classroom classroom);
    List<Classroom> findAllClassrooms();
    Optional<Classroom> findClassroomById(long classroomId);
    long createSlot(Connection conn, TimetableSlot slot);
    boolean hasClassroomConflict(Connection conn, long classroomId, DayOfWeek day, LocalTime start, LocalTime end);
    boolean hasFacultyConflict(Connection conn, long facultyId, DayOfWeek day, LocalTime start, LocalTime end);
    boolean hasSectionConflict(Connection conn, long sectionId, DayOfWeek day, LocalTime start, LocalTime end);
    List<TimetableSlot> findSlotsBySection(long sectionId);
    List<TimetableSlot> findSlotsByFaculty(long facultyId);
}
