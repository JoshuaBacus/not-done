package com.example.capstone.controller;

import com.example.capstone.MainApplication;
import com.example.capstone.database.UserDAO;
import com.example.capstone.model.User;
import com.example.capstone.util.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private ComboBox<String> roleCombo;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        roleCombo.getItems().setAll("staff", "admin");
        roleCombo.setValue("staff");
    }

    @FXML
    public void onLogin() {
        User user = userDAO.login(usernameField.getText().trim(), passwordField.getText());

        if (user == null) {
            showMessage("Invalid username or password.");
            return;
        }

        SessionManager.getInstance().setCurrentUser(user);
        openDashboard();
    }

    @FXML
    public void onCreateAccount() {
        if (fullNameField.getText().trim().isEmpty()
                || newUsernameField.getText().trim().isEmpty()
                || newPasswordField.getText().isEmpty()) {
            showMessage("Full name, username, and password are required.");
            return;
        }

        if (userDAO.usernameExists(newUsernameField.getText().trim())) {
            showMessage("Username is already taken.");
            return;
        }

        User user = new User();
        user.setFullName(fullNameField.getText().trim());
        user.setUsername(newUsernameField.getText().trim());
        user.setPassword(newPasswordField.getText());
        user.setRole(roleCombo.getValue());

        if (!userDAO.add(user)) {
            showMessage("Account could not be created. Check that the username is unique and the database is connected.");
            return;
        }

        showMessage("Account created. You can now sign in.");
        fullNameField.clear();
        newUsernameField.clear();
        newPasswordField.clear();
        roleCombo.setValue("staff");
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 720);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("CoreStock");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception e) {
            showMessage("Could not open dashboard.");
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
