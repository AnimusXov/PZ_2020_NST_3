package org.main;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import jfxtras.styles.jmetro.JMetro;
import jfxtras.styles.jmetro.JMetroStyleClass;
import jfxtras.styles.jmetro.Style;
import org.entities.DepartmentsEntity;
import org.entities.EmployeeEntity;
import org.entities.UserEntity;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernateutil.HibernateUtil;
import org.utils.PasswordHasher;
import org.utils.UserSession;

import java.io.IOException;
import java.util.List;


public class LoginController {

    public Label test;
    public TextField username;
    public Button login;
    public PasswordField password;
    public AnchorPane anchorPane;


    @FXML
    private void openMainWindow() throws IOException {

        Stage primaryStage = (Stage) username.getScene().getWindow();
        Scene scene;
        FXMLLoader fxmlLoader = new
                FXMLLoader(getClass().getResource("main.fxml"));
        Parent root1 = fxmlLoader.load();
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        scene = (new Scene(root1));
        stage.setScene(scene);
        JMetro jMetro = new JMetro(Style.DARK);
        jMetro.setScene(scene);
        stage.setResizable(false);
        primaryStage.close();
        stage.show();
    }

    /**
     * Checks the entered credentials. The password is verified in Java against
     * the stored hash; legacy plain-text passwords are re-hashed on first login.
     */
    private boolean validateUser() {
        String login = username.getText();
        String plainPassword = password.getText();
        if (login == null || login.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            return false;
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                List<UserEntity> resultList = session
                        .createQuery("from UserEntity where username = :username", UserEntity.class)
                        .setParameter("username", login.trim())
                        .getResultList();

                UserEntity user = resultList.stream()
                        .filter(candidate -> passwordMatches(candidate, plainPassword))
                        .findFirst()
                        .orElse(null);

                if (user == null) {
                    tx.commit();
                    return false;
                }

                if (!PasswordHasher.isHashed(user.getPassword())) {
                    user.setPassword(PasswordHasher.hash(plainPassword));
                }

                UserSession.login(user.getUsername(), accessLevelOf(user), departmentNameOf(user));
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    static boolean passwordMatches(UserEntity user, String plainPassword) {
        return user != null && PasswordHasher.verify(plainPassword, user.getPassword());
    }

    static int accessLevelOf(UserEntity user) {
        Integer level = user.getAccess_level();
        return level == null ? UserSession.ACCESS_WORKER : level;
    }

    static String departmentNameOf(UserEntity user) {
        EmployeeEntity employee = user.getEmployeeEntity();
        if (employee == null) {
            return null;
        }
        DepartmentsEntity department = employee.getDepartament();
        return department == null ? null : department.getDep_name();
    }


    @FXML
    private void handleButtonAction(ActionEvent event) throws IOException {
        boolean valid;
        try {
            valid = validateUser();
        } catch (RuntimeException | ExceptionInInitializerError | NoClassDefFoundError e) {
            System.err.println("Login failed: " + e);
            test.setText("Brak połączenia z bazą danych");
            return;
        }
        if (valid) {
            test.setText("Zalogowano pomyślnie");
            openMainWindow();
        } else {
            test.setText("Nie poprawne Hasło lub Login");
        }
    }

    @FXML
    void initialize() {
        anchorPane.getStyleClass().add(JMetroStyleClass.BACKGROUND);
    }
}
