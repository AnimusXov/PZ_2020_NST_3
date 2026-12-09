package org.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the validation of the "add user" form.
 */
class UsersControllerTest {

    @Test
    void acceptsCompleteForm() {
        assertTrue(UsersController.isValidNewUser("jan", "secret", "1", "Jan", "Kowalski"));
        assertTrue(UsersController.isValidNewUser("jan", "secret", " 3 ", "Jan", "Kowalski"));
    }

    @Test
    void rejectsMissingFields() {
        assertFalse(UsersController.isValidNewUser("", "secret", "1", "Jan", "Kowalski"));
        assertFalse(UsersController.isValidNewUser("jan", " ", "1", "Jan", "Kowalski"));
        assertFalse(UsersController.isValidNewUser("jan", "secret", "1", null, "Kowalski"));
    }

    @Test
    void rejectsInvalidAccessLevel() {
        assertFalse(UsersController.isValidNewUser("jan", "secret", "0", "Jan", "Kowalski"));
        assertFalse(UsersController.isValidNewUser("jan", "secret", "4", "Jan", "Kowalski"));
        // used to throw NumberFormatException
        assertFalse(UsersController.isValidNewUser("jan", "secret", "admin", "Jan", "Kowalski"));
    }
}
