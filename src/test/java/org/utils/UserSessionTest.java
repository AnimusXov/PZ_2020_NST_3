package org.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserSessionTest {

    @AfterEach
    void tearDown() {
        UserSession.logout();
    }

    @Test
    void loginAndLogout() {
        UserSession.login("Kierownik", UserSession.ACCESS_MANAGER, "HR");
        assertEquals("Kierownik", UserSession.getUsername());
        assertEquals(UserSession.ACCESS_MANAGER, UserSession.getAccessLevel());
        assertEquals("HR", UserSession.getDepartmentName());
        assertFalse(UserSession.isWorker());

        UserSession.logout();
        assertNull(UserSession.getUsername());
        assertNull(UserSession.getDepartmentName());
    }

    @Test
    void unknownAccessLevelIsTreatedAsWorker() {
        UserSession.login("x", 7, null);
        assertTrue(UserSession.isWorker());
        UserSession.login("x", UserSession.ACCESS_ADMIN, null);
        assertFalse(UserSession.isWorker());
    }
}
