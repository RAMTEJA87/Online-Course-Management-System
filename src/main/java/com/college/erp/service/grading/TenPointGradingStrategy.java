package com.college.erp.service.grading;

import com.college.erp.model.GradingScale;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Default 10-point grading strategy using configurable grading_scales thresholds.
 * Enforces subject-specific pass_marks before applying percentage thresholds.
 */
public class TenPointGradingStrategy implements GradingStrategy {

    @Override
    public GradingScale resolveGrade(BigDecimal marksObtained, BigDecimal maxMarks, BigDecimal passMarks, List<GradingScale> scales) {
        if (marksObtained.compareTo(passMarks) < 0) {
            return new GradingScale(null, "F", BigDecimal.ZERO, BigDecimal.ZERO);
        }
        BigDecimal percentage = marksObtained
                .multiply(BigDecimal.valueOf(100))
                .divide(maxMarks, 2, RoundingMode.HALF_UP);

        return scales.stream()
                .sorted(Comparator.comparing(GradingScale::getMinimumPercentage).reversed())
                .filter(s -> percentage.compareTo(s.getMinimumPercentage()) >= 0)
                .findFirst()
                .orElse(new GradingScale(null, "F", BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
