package org.main;

import javafx.scene.control.Button;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.utils.UserSession;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("Creates JavaFX controls, which needs an initialised JavaFX toolkit (a display). "
        + "Run manually on a desktop, e.g. after starting the toolkit with Platform.startup().")
class MainControllerTest {

    @AfterEach
    void tearDown() {
        UserSession.logout();
    }

    private static MainController controller() {
        MainController controller = new MainController();
        controller.manageUsers = new Button();
        controller.materials = new Button();
        controller.manager_button = new Button();
        controller.taskList = new Button();
        return controller;
    }

    @Test
    void workerOnlySeesTasks() {
        UserSession.login("Pracownik", UserSession.ACCESS_WORKER, "Ślusarnia");
        MainController controller = controller();
        controller.accessCheck();
        assertTrue(controller.manageUsers.isDisabled());
        assertTrue(controller.materials.isDisabled());
        assertTrue(controller.manager_button.isDisabled());
        assertFalse(controller.taskList.isDisabled());
    }

    @Test
    void managerCannotManageUsers() {
        UserSession.login("Kierownik", UserSession.ACCESS_MANAGER, "HR");
        MainController controller = controller();
        controller.accessCheck();
        assertTrue(controller.manageUsers.isDisabled());
        assertFalse(controller.materials.isDisabled());
    }
}
