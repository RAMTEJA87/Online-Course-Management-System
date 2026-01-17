package com.college.erp.unit;

import com.college.erp.model.AttendanceRecord;
import com.college.erp.model.enums.AttendanceStatus;
import com.college.erp.service.AttendanceService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceServiceTest {

    private final AttendanceService service = new AttendanceService(null, null, null, null, null, null);

    @Test
    void zeroSessionsReturnsNull() {
        assertNull(service.calculateAttendancePercentage(List.of()));
    }

    @Test
    void presentAndLateCountAsAttendedWhileOnDutyAndAbsentDoNot() {
        List<AttendanceRecord> records = List.of(
                new AttendanceRecord(1L, 1L, 1L, AttendanceStatus.PRESENT, null),
                new AttendanceRecord(2L, 2L, 1L, AttendanceStatus.LATE, null),
                new AttendanceRecord(3L, 3L, 1L, AttendanceStatus.ABSENT, null),
                new AttendanceRecord(4L, 4L, 1L, AttendanceStatus.ON_DUTY, null)
        );
        // 2 attended out of 4 = 50.00%
        assertEquals(new BigDecimal("50.00"), service.calculateAttendancePercentage(records));
    }
}
