package com.example.gpaconvert;

import com.example.gpaconvert.Database.DatabaseHandler;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML private PasswordField passwordField;
    @FXML private TextField usernameField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Button signUpButton;
    @FXML private ProgressIndicator loginProgress;

    private DatabaseHandler databaseHandler;

    @FXML
    public void initialize() {
        // Initialize database handler
        databaseHandler = new DatabaseHandler();

        // Clear any error messages
        errorLabel.setText("");
        loginProgress.setVisible(false);

        // Add key event handler to enable login on Enter key
        passwordField.setOnKeyPressed(this::handleEnterKey);
        usernameField.setOnKeyPressed(this::handleEnterKey);

        // Style the login button with hover effect
        loginButton.setOnMouseEntered(e ->
                loginButton.setStyle("-fx-background-color: #45a049; -fx-text-fill: white;"));
        loginButton.setOnMouseExited(e ->
                loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"));

        // Add tooltip to the login button
        loginButton.setTooltip(new Tooltip("Click to authenticate"));

        // Style the sign-up button if it exists
        if (signUpButton != null) {
            signUpButton.setOnMouseEntered(e ->
                    signUpButton.setStyle("-fx-background-color: #3a87c4; -fx-text-fill: white;"));
            signUpButton.setOnMouseExited(e ->
                    signUpButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;"));

            signUpButton.setTooltip(new Tooltip("Create a new account"));
        }
    }


    private void handleEnterKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin(new ActionEvent());
        }
    }


    @FXML
    private void handleLogin(ActionEvent event) {
        // Show progress indicator and disable button to prevent multiple clicks
        loginProgress.setVisible(true);
        loginButton.setDisable(true);
        errorLabel.setText("");

        // Simulate network delay for authentication
        new Thread(() -> {
            try {
                Thread.sleep(800); // Simulate authentication delay

                Platform.runLater(() -> {
                    performAuthentication();
                    loginProgress.setVisible(false);
                    loginButton.setDisable(false);
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() -> {
                    loginProgress.setVisible(false);
                    loginButton.setDisable(false);
                    showError("Authentication process was interrupted");
                });
            }
        }).start();
    }

    private void performAuthentication() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password cannot be empty");
            return;
        }

        // Authenticate using database
        try {
            if (databaseHandler.authenticateUser(username, password)) {
                loginSuccessful();
            } else {
                loginFailed();
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Database authentication failed: " + e.getMessage());
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gpaconvert/signup.fxml"));
            Parent root = loader.load();

            // Add a transition effect
            FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            Stage stage = (Stage) passwordField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("GPA Converter - Sign Up");

            // Play transition
            fadeIn.play();

        } catch (IOException e) {
            showError("Error loading sign-up form: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loginSuccessful() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gpaconvert/form.fxml"));
            Parent root = loader.load();

            // Add a transition effect
            FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            Stage stage = (Stage) passwordField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Student GPA Form");

            // Play transition
            fadeIn.play();

        } catch (IOException e) {
            showError("Error loading form: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loginFailed() {
        showError("Invalid username or password!");

        // Clear password field but keep username
        passwordField.clear();

        // Shake animation for error feedback
        double originalX = errorLabel.getLayoutX();
        Thread shakeThread = new Thread(() -> {
            try {
                for (int i = 0; i < 10; i++) {
                    final int offset = (i % 2 == 0) ? 5 : -5;
                    Platform.runLater(() ->
                            errorLabel.setLayoutX(originalX + offset));
                    Thread.sleep(50);
                }
                Platform.runLater(() -> errorLabel.setLayoutX(originalX));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        shakeThread.setDaemon(true);
        shakeThread.start();
    }


    private void showError(String message) {
        errorLabel.setText(message);

        // Create fade-in effect for the error
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), errorLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }
}