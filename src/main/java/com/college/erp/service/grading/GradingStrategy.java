package com.college.erp.service.grading;

import com.college.erp.model.GradingScale;

import java.math.BigDecimal;
import java.util.List;

/**
 * Strategy interface for converting marks into grades and grade points.
 */
public interface GradingStrategy {
    GradingScale resolveGrade(BigDecimal marksObtained, BigDecimal maxMarks, BigDecimal passMarks, List<GradingScale> scales);
}
