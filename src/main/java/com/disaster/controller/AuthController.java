package com.disaster.controller;

import com.disaster.dto.AuthDtos;
import com.disaster.javafx.DashboardUI;
import com.disaster.javafx.LoginUI;
import com.disaster.javafx.RegisterUI;
import com.disaster.util.ClientSession;
import com.disaster.util.RestClient;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AuthController {

    private final Stage stage;
    private final RestClient restClient;

    public AuthController(Stage stage, RestClient restClient) {
        this.stage = stage;
        this.restClient = restClient;
    }

    /**
     * Validates credentials against MySQL-backed servlet; opens dashboard on success.
     */
    public void handleLogin(String username, String password, Label statusLabel) {
        statusLabel.setText("Signing in...");
        new Thread(() -> {
            try {
                AuthDtos.AuthResponse resp = restClient.postLogin(username, password);
                Platform.runLater(() -> {
                    if (resp.success) {
                        ClientSession.login(resp.userId, resp.username);
                        DashboardUI.show(stage, restClient);
                    } else {
                        statusLabel.setText(resp.message != null ? resp.message : "Login failed.");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() ->
                        statusLabel.setText("Error: " + ex.getMessage() + " — Is the server running?"));
            }
        }).start();
    }

    /**
     * Registers user with hashed password; redirects to login on success.
     */
    public void handleRegister(String username, String password, String confirmPassword, Label statusLabel) {
        statusLabel.setText("Registering...");
        new Thread(() -> {
            try {
                AuthDtos.AuthResponse resp = restClient.postRegister(username, password, confirmPassword);
                Platform.runLater(() -> {
                    if (resp.success) {
                        statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                        statusLabel.setText(resp.message);
                        LoginUI.show(stage, restClient);
                    } else {
                        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                        statusLabel.setText(resp.message != null ? resp.message : "Registration failed.");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() ->
                        statusLabel.setText("Error: " + ex.getMessage()));
            }
        }).start();
    }

    /**
     * Navigate from Login to Register screen.
     */
    public void goToRegister() {
        RegisterUI.show(stage, restClient);
    }

    /**
     * Clear session and return to login.
     */
    public static void logout(Stage stage, RestClient restClient) {
        ClientSession.logout();
        LoginUI.show(stage, restClient);
    }
}
