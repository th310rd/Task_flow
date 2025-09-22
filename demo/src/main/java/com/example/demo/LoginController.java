package com.example.demo;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoginController {
    @FXML
    private TextField nameField;
    @FXML
    private PasswordField passwordField;

    private DatabaseManager databaseManager;

    public LoginController() {
        this.databaseManager = new DatabaseManager();
    }

    @FXML
private void handleSignIn(ActionEvent event) {
        String username = nameField.getText();
        String password = passwordField.getText();

    if (isValid(username,password)) {
        if (DatabaseManager.checkUserDetails(username, password)) {
            showAlert("Login Successful!", "Welcome, " + username + "!");
            clearFields();
            try {
                HelloApplication.getInstance().showMainPage();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Error", "Failed to load main page.");
            }
        } else {
            showAlert("Login Failed!", "Invalid username or password.");
        }
    } else {
        showAlert("Login Failed!", "Invalid username or password.");
    }
}

    @FXML
    private void handleSignUp(ActionEvent event) {
        try {
            HelloApplication.getInstance().showSignUp();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load sign-up view.");
        }
    }


    private boolean isValid(String username, String password) {
        return !username.isEmpty() && !password.isEmpty();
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
