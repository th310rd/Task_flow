package com.example.demo;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class SignUpController {

    @FXML
    private TextField nameField;

    @FXML
    private PasswordField passwordField;

    public static DatabaseManager databaseManager;

    static {
        databaseManager = new DatabaseManager();
    }

    public SignUpController() {
    }
@FXML
private void handleSignIn(ActionEvent event) {
    try {
        HelloApplication.getInstance().showLogin();
    } catch (IOException e) {
        e.printStackTrace();
    }
}

    @FXML
private void handleSignUp(ActionEvent event) {
    if (nameField != null) {
        String name = nameField.getText();
        String password = passwordField.getText();

        if (isValid(name, password)) {
            if (DatabaseManager.checkUserDetails(name, password)) {
                showAlert("Sign Up Failed!", "This username already exists in the database.");
            } else {
                DatabaseManager.insertUser(name, password);
                showAlert("Sign Up Successful!", "Welcome, " + name + "!");
                clearFields();
            }
        } else {
            showAlert("Sign Up Failed!", "Invalid name or password.");
        }
    } else {
        showAlert("Sign Up Failed!", "Invalid name or password. (nameField is null)");
    }
}

    private boolean isValid(String name, String password) {
        return !name.isEmpty()  && !password.isEmpty();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields() {
        nameField.clear();
        passwordField.clear();
    }
}