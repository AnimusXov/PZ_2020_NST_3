package org.main;

import org.entities.DepartmentsEntity;
import org.entities.EmployeeEntity;
import org.entities.UserEntity;
import org.junit.jupiter.api.Test;
import org.utils.PasswordHasher;
import org.utils.UserSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the credential logic of the login window without a database or a display.
 */
class LoginControllerTest {

    private static UserEntity user(String password, Integer level) {
        UserEntity user = new UserEntity();
        user.setUsername("Admin");
        user.setPassword(password);
        user.setAccess_level(level);
        return user;
    }

    @Test
    void hashedPasswordIsAccepted() {
        UserEntity user = user(PasswordHasher.hash("123456"), 3);
        assertTrue(LoginController.passwordMatches(user, "123456"));
        assertFalse(LoginController.passwordMatches(user, "1234567"));
    }

    @Test
    void legacyPlainTextPasswordIsStillAccepted() {
        assertTrue(LoginController.passwordMatches(user("haslo", 1), "haslo"));
        assertFalse(LoginController.passwordMatches(user("haslo", 1), "Haslo"));
    }

    @Test
    void missingUserIsRejected() {
        assertFalse(LoginController.passwordMatches(null, "x"));
    }

    @Test
    void departmentNameIsNullSafe() {
        UserEntity user = user("x", 1);
        assertNull(LoginController.departmentNameOf(user));

        EmployeeEntity employee = new EmployeeEntity();
        user.setEmployeeEntity(employee);
        assertNull(LoginController.departmentNameOf(user));

        DepartmentsEntity dep = new DepartmentsEntity();
        dep.setDep_name("Ślusarnia");
        employee.setDepartament(dep);
        assertEquals("Ślusarnia", LoginController.departmentNameOf(user));
    }

    @Test
    void missingAccessLevelFallsBackToWorker() {
        assertEquals(UserSession.ACCESS_WORKER, LoginController.accessLevelOf(user("x", null)));
        assertEquals(UserSession.ACCESS_ADMIN, LoginController.accessLevelOf(user("x", 3)));
    }
}
