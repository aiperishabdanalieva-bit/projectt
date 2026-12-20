package com.example.projectt.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminAccountTests {

    private final AdminAccount admin = new AdminAccount("admin", "admin123");

    @Test
    void acceptsOnlyTheManagersLoginAndPassword() {
        assertTrue(admin.matches("admin", "admin123"));
        assertTrue(admin.matches(" Admin ", "admin123 "));   // spaces and letter case of the login do not matter
        assertFalse(admin.matches("admin", "wrong"));
        assertFalse(admin.matches("+996 555 111222", "demo123"));
        assertFalse(admin.matches(null, null));
    }
}
