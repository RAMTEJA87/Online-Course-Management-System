package com.college.erp.unit;

import com.college.erp.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifySuccess() {
        String hash = PasswordUtil.hashPassword("Secret@123");
        assertTrue(hash.startsWith("PBKDF2WithHmacSHA256:"));
        assertTrue(PasswordUtil.verifyPassword("Secret@123", hash));
    }

    @Test
    void verifyFailsForWrongPassword() {
        String hash = PasswordUtil.hashPassword("Secret@123");
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
    }

    @Test
    void verifyFailsForMalformedHash() {
        assertFalse(PasswordUtil.verifyPassword("Secret@123", "not-a-valid-hash"));
    }
}
