package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.IOException;

public class HelloApplication extends Application {

    private static HelloApplication instance;
    private Stage primaryStage;

    public static HelloApplication getInstance() {
        return instance;
    }

    @Override
    public void init() throws Exception {
        super.init();
        instance = this;
    }

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseManager.createDatabase();
        primaryStage = stage;
        primaryStage.getIcons().add(new Image("file:src/main/resources/com/example/demo/task-manager-high-resolution-logo.png"));
        showLogin();
    }

    public void showLogin() throws IOException {
        Parent root = loadFXML("login-view.fxml");
        setScene(root, "Login");
    }

    public void showSignUp() throws IOException {
        Parent root = loadFXML("sign-up.fxml");
        setScene(root, "Sign-up");
    }

    public void showMainPage() throws IOException {
        Parent root = loadFXML("hello-view.fxml");
        setScene(root, "Task Manager");
        primaryStage.getScene().getStylesheets().add(getClass().getResource("hello-view.css").toExternalForm());
    }

    private Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
        return fxmlLoader.load();
    }

    private void setScene(Parent root, String title) {
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
        primaryStage.show();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}