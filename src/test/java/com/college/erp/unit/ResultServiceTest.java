package com.college.erp.unit;

import com.college.erp.model.GradingScale;
import com.college.erp.service.grading.TenPointGradingStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultServiceTest {

    private final TenPointGradingStrategy strategy = new TenPointGradingStrategy();
    private final List<GradingScale> scales = List.of(
            new GradingScale(1L, "O", new BigDecimal("90.00"), new BigDecimal("10.00")),
            new GradingScale(2L, "A+", new BigDecimal("80.00"), new BigDecimal("9.00")),
            new GradingScale(3L, "A", new BigDecimal("70.00"), new BigDecimal("8.00")),
            new GradingScale(4L, "B+", new BigDecimal("60.00"), new BigDecimal("7.00")),
            new GradingScale(5L, "B", new BigDecimal("50.00"), new BigDecimal("6.00")),
            new GradingScale(6L, "C", new BigDecimal("40.00"), new BigDecimal("5.00")),
            new GradingScale(7L, "F", new BigDecimal("0.00"), new BigDecimal("0.00"))
    );

    @Test
    void passMarkOverrideForcesGradeF() {
        // 45 out of 100 is 45%, but if passMarks = 50, grade must be F (0 points)
        GradingScale grade = strategy.resolveGrade(
                new BigDecimal("45"), new BigDecimal("100"), new BigDecimal("50"), scales);
        assertEquals("F", grade.getGrade());
        assertEquals(BigDecimal.ZERO, grade.getGradePoints());
    }

    @Test
    void highMarksResolveToTopGrade() {
        GradingScale grade = strategy.resolveGrade(
                new BigDecimal("92"), new BigDecimal("100"), new BigDecimal("40"), scales);
        assertEquals("O", grade.getGrade());
        assertEquals(new BigDecimal("10.00"), grade.getGradePoints());
    }
}
