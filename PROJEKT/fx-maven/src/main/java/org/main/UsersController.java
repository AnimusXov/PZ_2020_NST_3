package org.main;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.util.converter.IntegerStringConverter;
import javafx.util.converter.ShortStringConverter;
import jfxtras.styles.jmetro.JMetroStyleClass;
import org.entities.DepartmentsEntity;
import org.entities.EmployeeEntity;
import org.entities.TaskEntity;
import org.entities.UserEntity;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernateutil.HibernateUtil;
import org.service.GenericServiceImpl;
import org.service.IGenericService;
import org.utils.PasswordHasher;
import org.utils.UserSession;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;

public class UsersController {
    static final String PASSWORD_MASK = "********";

    public Button add;
    public Button more_info;
    public Button edit;
    public Button delete;
    public AnchorPane anchorPane;
    public TableColumn<UserEntity, String> username;
    public TableColumn<UserEntity, String> password;
    public TableColumn<UserEntity, Integer> access_level;
    public TableView<UserEntity> userList;
    public TextField username_textField;
    public TextField password_textField;
    public TextField accessLevel_textField;
    public TextField name_textField;
    public TextField surname_textField;
    public Label information_label;
    public TableColumn<EmployeeEntity, String> employee_name;
    public TableColumn<EmployeeEntity, String> employee_surname;
    public TableView<EmployeeEntity> employeeList;
    public TextField dep_txtField;
    public ComboBox<DepartmentsEntity> comboBox_dep;

    IGenericService<UserEntity> usersService = new GenericServiceImpl<>(
            UserEntity.class, HibernateUtil.getSessionFactory());
    IGenericService<EmployeeEntity> employeeSerive = new GenericServiceImpl<>(
            EmployeeEntity.class, HibernateUtil.getSessionFactory());
    IGenericService<DepartmentsEntity> depService = new GenericServiceImpl<>(
            DepartmentsEntity.class, HibernateUtil.getSessionFactory());

    /* Add new User */
    @FXML
    private void handleButtonAction(ActionEvent event) throws IOException {
        DepartmentsEntity selectedDep = comboBox_dep.getValue();
        if(checkIfEmpty() && selectedDep != null) {
            EmployeeEntity emp_employee = new EmployeeEntity();
            UserEntity emp_user = new UserEntity();

            emp_user.setUsername(username_textField.getText().trim());
            // never store the plain-text password
            emp_user.setPassword(PasswordHasher.hash(password_textField.getText()));
            emp_user.setAccess_level(Integer.valueOf(accessLevel_textField.getText().trim()));

            emp_employee.setName(name_textField.getText());
            emp_employee.setSurname(surname_textField.getText());

            emp_employee.setUser(emp_user);
            emp_user.setEmployeeEntity(emp_employee);

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    // look the department up by its id (not by its position in the combo box)
                    DepartmentsEntity emp_dep = session.get(DepartmentsEntity.class, selectedDep.getDepId());
                    emp_employee.setDepartament(emp_dep);
                    session.persist(emp_user);
                    tx.commit();
                } catch (RuntimeException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    throw e;
                }
            }

            userList.getItems().add(emp_user);
            userList.refresh();
            password_textField.clear();

            information_label.setText("Dodano Użytkownika Pomyślnie");
        }
        else
            information_label.setText("Wypełnij wszystkie pola");
    }
    @FXML
    private void handleEditButtonAction(ActionEvent event) throws IOException {
        for (UserEntity emp_user:userList.getItems()
        ) {usersService.update(emp_user);
        }
        userList.refresh();
    }
    @FXML
    private void handleDeleteButtonAction(ActionEvent event) throws  IOException{
        UserEntity userEntity = userList.getSelectionModel().getSelectedItem();
        if (userEntity == null) {
            return;
        }
        usersService.delete(userEntity);
        userList.getItems().remove(userEntity);
        userList.refresh();
    }
    @FXML
    private void handleMoreInfoButtonAction(ActionEvent event) throws  IOException{
        if(userList.getSelectionModel().getSelectedIndex() != -1) {
            employeeList.getItems().clear();
            EmployeeEntity employee = userList.getSelectionModel().getSelectedItem().getEmployeeEntity();
            if (employee != null) {
                employeeList.getItems().add(employee);
            }
            employeeList.refresh();
        }


    }

    public void changeUserNameCellEvent(TableColumn.CellEditEvent cellEditEvent){
        UserEntity userSelected = (UserEntity) cellEditEvent.getRowValue();
        String newName = (String) cellEditEvent.getNewValue();
        if (newName == null || newName.isBlank()) {
            userList.refresh();
            return;
        }
        userSelected.setUsername(newName.trim());
        usersService.update(userSelected);



    }
    public void changePasswordCellEvent(TableColumn.CellEditEvent cellEditEvent){
        UserEntity userSelected = (UserEntity) cellEditEvent.getRowValue();
        String newPassword = (String) cellEditEvent.getNewValue();
        // the column only shows a mask; ignore edits that did not enter a new password
        if (newPassword == null || newPassword.isBlank() || PASSWORD_MASK.equals(newPassword)) {
            userList.refresh();
            return;
        }
        userSelected.setPassword(PasswordHasher.hash(newPassword));
        usersService.update(userSelected);
        userList.refresh();
    }
    public void changeAccessLevelCellEvent(TableColumn.CellEditEvent cellEditEvent){
        UserEntity userSelected = (UserEntity) cellEditEvent.getRowValue();
        Integer emp = (Integer) cellEditEvent.getNewValue();
        if (emp == null || emp < UserSession.ACCESS_WORKER || emp > UserSession.ACCESS_ADMIN) {
            userList.refresh();
            return;
        }
        userSelected.setAccess_level(emp);
        usersService.update(userSelected);
    }

    public void initialize() {
        List<DepartmentsEntity> dummy_list = depService.getAll();
        dummy_list.sort(Comparator.comparing(DepartmentsEntity::getDepId));

        comboBox_dep.getItems().addAll(dummy_list);

        username.setCellValueFactory(new PropertyValueFactory<>("username"));
        // password hashes are never displayed
        password.setCellValueFactory(cellData -> new SimpleStringProperty(PASSWORD_MASK));
        access_level.setCellValueFactory(new PropertyValueFactory<>("access_level"));
        userList.getItems().addAll(usersService.getAll());

        employee_name.setCellValueFactory(new PropertyValueFactory<>("name"));
        employee_surname.setCellValueFactory(new PropertyValueFactory<>("surname"));

        username.setCellFactory(TextFieldTableCell.forTableColumn());
        password.setCellFactory(TextFieldTableCell.forTableColumn());
        access_level.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));

        // the table is editable, but the edit handlers were never registered, so edits were lost
        username.setOnEditCommit(this::changeUserNameCellEvent);
        password.setOnEditCommit(this::changePasswordCellEvent);
        access_level.setOnEditCommit(this::changeAccessLevelCellEvent);

        anchorPane.getStyleClass().add(JMetroStyleClass.BACKGROUND);
    }


    boolean  checkIfEmpty(){
        return isValidNewUser(username_textField.getText(), password_textField.getText(),
                accessLevel_textField.getText(), name_textField.getText(), surname_textField.getText());
    }

    /** All fields must be filled in and the access level must be 1, 2 or 3. */
    static boolean isValidNewUser(String username, String password, String accessLevel,
                                  String name, String surname) {
        if (isBlank(username) || isBlank(password) || isBlank(accessLevel) || isBlank(name) || isBlank(surname)) {
            return false;
        }
        try {
            int level = Integer.parseInt(accessLevel.trim());
            return level >= UserSession.ACCESS_WORKER && level <= UserSession.ACCESS_ADMIN;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
