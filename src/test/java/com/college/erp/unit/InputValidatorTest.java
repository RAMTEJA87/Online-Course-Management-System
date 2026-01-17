package com.college.erp.unit;

import com.college.erp.exception.ValidationException;
import com.college.erp.util.InputValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    @Test
    void requireNonBlankTrimsAndAcceptsValid() {
        assertEquals("CSE", InputValidator.requireNonBlank("  CSE  ", "Code"));
    }

    @Test
    void requireNonBlankThrowsOnEmpty() {
        assertThrows(ValidationException.class, () -> InputValidator.requireNonBlank("   ", "Code"));
    }

    @Test
    void requirePositiveIdRejectsZeroAndNegative() {
        assertThrows(ValidationException.class, () -> InputValidator.requirePositiveId(0, "ID"));
        assertThrows(ValidationException.class, () -> InputValidator.requirePositiveId(-5, "ID"));
        assertEquals(10L, InputValidator.requirePositiveId(10L, "ID"));
    }

    @Test
    void requireAmountInRangeValidatesBounds() {
        assertThrows(ValidationException.class,
                () -> InputValidator.requireAmountInRange(new BigDecimal("101"), BigDecimal.ZERO, new BigDecimal("100"), "Marks"));
        assertEquals(new BigDecimal("85"),
                InputValidator.requireAmountInRange(new BigDecimal("85"), BigDecimal.ZERO, new BigDecimal("100"), "Marks"));
    }
}
