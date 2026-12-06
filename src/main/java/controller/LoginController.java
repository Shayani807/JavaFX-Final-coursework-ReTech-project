package com.retech.controller;

import com.retech.model.User;
import com.retech.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private Button togglePasswordButton;
    @FXML private Button clearButton;
    @FXML private Button resetButton;
    @FXML private Label statusLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        passwordField.setOnAction(e -> handleLogin());
        visiblePasswordField.setOnAction(e -> handleLogin());
    }

    // SHOW / HIDE PASSWORD
    @FXML
    private void togglePasswordVisibility() {

        if (passwordField.isVisible()) {

            visiblePasswordField.setText(passwordField.getText());

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);

            togglePasswordButton.setText("🙈");

        } else {

            passwordField.setText(visiblePasswordField.getText());

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);

            togglePasswordButton.setText("👁");
        }
    }

    // LOGIN AND OPEN DASHBOARD
    @FXML
    private void handleLogin() {

        String username = usernameField.getText().trim();

        String password = passwordField.isVisible()
                ? passwordField.getText()
                : visiblePasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {

            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Please enter username and password.");

            return;
        }

        try {

            User user = authService.login(username, password);

            if (user == null) {

                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText(
                        "Invalid username or password. Please try again."
                );

                passwordField.clear();
                visiblePasswordField.clear();

                return;
            }

            // LOAD DASHBOARD FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Dashboard.fxml")
            );

            Parent dashboardRoot = loader.load();

            // GET CURRENT WINDOW
            Stage stage = (Stage) usernameField.getScene().getWindow();

            // CREATE DASHBOARD SCENE
            Scene dashboardScene = new Scene(
                    dashboardRoot,
                    1200,
                    750
            );

            // OPEN DASHBOARD
            stage.setTitle("ReTech - Repair Management System");
            stage.setScene(dashboardScene);
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();

            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText(
                    "Dashboard loading failed: " + e.getMessage()
            );

        } catch (Exception e) {

            e.printStackTrace();

            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText(
                    "Login error: " + e.getMessage()
            );
        }
    }

    // CLEAR
    @FXML
    private void handleClear() {

        usernameField.clear();
        passwordField.clear();
        visiblePasswordField.clear();

        statusLabel.setText("");

        resetPasswordToHide();

        usernameField.requestFocus();
    }

    // RESET
    @FXML
    private void handleReset() {

        handleClear();

        statusLabel.setStyle("-fx-text-fill: #078b5a;");
        statusLabel.setText("Form reset successfully.");
    }

    // RESET PASSWORD FIELD TO HIDDEN
    private void resetPasswordToHide() {

        if (!passwordField.isVisible()) {

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);

            togglePasswordButton.setText("👁");
        }
    }
}