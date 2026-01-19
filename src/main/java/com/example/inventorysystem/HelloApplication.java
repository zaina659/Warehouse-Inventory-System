
package com.example.inventorysystem;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        // ✅ Create default admin user if none exists
        Authentication.createDefaultUserIfNone("admin", "admin123");

        // --- Title ---
        Label titleLabel = new Label("Inventory System Login");
        titleLabel.setFont(Font.font("Segoe UI Semibold", 24));
        titleLabel.setTextFill(Color.web("#0D47A1"));
        titleLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(13,71,161,0.3), 6, 0, 0, 2);");

        // --- Input Fields (Smaller width) ---
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMinWidth(140);
        usernameField.setPrefWidth(180);
        usernameField.setMaxWidth(220);
        usernameField.setStyle("""
            -fx-background-color: rgba(255,255,255,0.95);
            -fx-background-radius: 8;
            -fx-padding: 8;
            -fx-font-size: 13px;
            -fx-border-color: #90CAF9;
            -fx-border-radius: 8;
            -fx-focus-color: #1565C0;
        """);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMinWidth(140);
        passwordField.setPrefWidth(180);
        passwordField.setMaxWidth(220);
        passwordField.setStyle("""
            -fx-background-color: rgba(255,255,255,0.95);
            -fx-background-radius: 8;
            -fx-padding: 8;
            -fx-font-size: 13px;
            -fx-border-color: #90CAF9;
            -fx-border-radius: 8;
            -fx-focus-color: #1565C0;
        """);

        // --- Login Button ---
        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(180);
        loginButton.setFont(Font.font("Segoe UI Semibold", 13));
        loginButton.setStyle("""
            -fx-background-color: linear-gradient(to right, #1E88E5, #1565C0);
            -fx-text-fill: white;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8;
            -fx-effect: dropshadow(gaussian, rgba(21,101,192,0.4), 6, 0, 0, 3);
        """);

        loginButton.setOnMouseEntered(e -> loginButton.setStyle("""
            -fx-background-color: linear-gradient(to right, #42A5F5, #1976D2);
            -fx-text-fill: white;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8;
            -fx-effect: dropshadow(gaussian, rgba(25,118,210,0.6), 8, 0, 0, 4);
        """));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("""
            -fx-background-color: linear-gradient(to right, #1E88E5, #1565C0);
            -fx-text-fill: white;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8;
            -fx-effect: dropshadow(gaussian, rgba(21,101,192,0.4), 6, 0, 0, 3);
        """));

        // --- Message Label ---
        Label messageLabel = new Label();
        messageLabel.setFont(Font.font("Segoe UI", 12));
        messageLabel.setTextFill(Color.web("#C62828"));

        // --- Login Logic ---
        Runnable loginAction = () -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (Authentication.validateLogin(username, password)) {
                messageLabel.setTextFill(Color.web("#1B5E20"));
                messageLabel.setText("✅ Login successful!");
                new InventoryForm().openDashboard();
                stage.close();
            } else {
                messageLabel.setTextFill(Color.web("#C62828"));
                messageLabel.setText("❌ Invalid username or password.");
            }
        };

        loginButton.setOnAction(e -> loginAction.run());
        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) loginAction.run();
        });

        // --- Card Layout ---
        VBox formBox = new VBox(12, titleLabel, usernameField, passwordField, loginButton, messageLabel);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(25, 45, 25, 45));
        formBox.setStyle("""
            -fx-background-color: rgba(255,255,255,0.95);
            -fx-background-radius: 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 5);
        """);

        // --- Background (Modern blue gradient) ---
        StackPane root = new StackPane(formBox);
        root.setAlignment(Pos.CENTER);
        root.setStyle("""
            -fx-background-color: linear-gradient(to bottom right, #0D47A1, #1565C0, #42A5F5);
        """);

        Scene scene = new Scene(root, 700, 500);
        stage.setTitle("Inventory System - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
