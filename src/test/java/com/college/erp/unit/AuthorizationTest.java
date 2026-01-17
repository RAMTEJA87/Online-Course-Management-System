package com.college.erp.unit;

import com.college.erp.exception.AuthorizationException;
import com.college.erp.model.User;
import com.college.erp.model.enums.Role;
import com.college.erp.service.AuthService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthorizationTest {

    private final AuthService authService = new AuthService(null);

    @Test
    void adminAllowedForAdminEndpoint() {
        User admin = new User(1L, "admin", "hash", Role.ADMIN, true, null);
        assertDoesNotThrow(() -> authService.requireRole(admin, Role.ADMIN));
    }

    @Test
    void studentDeniedForAdminEndpoint() {
        User student = new User(2L, "stud1", "hash", Role.STUDENT, true, null);
        assertThrows(AuthorizationException.class, () -> authService.requireRole(student, Role.ADMIN));
    }

    @Test
    void nullUserDenied() {
        assertThrows(AuthorizationException.class, () -> authService.requireRole(null, Role.ADMIN));
    }
}
