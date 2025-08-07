package com.example.gpaconvert;

import com.example.gpaconvert.Database.DatabaseHandler;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;


 // Controller for the sign-up screen of the GPA Converter application.
 // Handles new user registration and storing credentials in the database.

public class SignUpController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button signUpButton;
    @FXML private Label errorLabel;
    @FXML private ProgressIndicator signUpProgress;
    @FXML private Button backToLoginButton;

    private DatabaseHandler databaseHandler;

    @FXML
    public void initialize() {
        // Clear any error messages
        errorLabel.setText("");
        signUpProgress.setVisible(false);

        // Initialize database handler
        databaseHandler = new DatabaseHandler();

        // Add key event handlers
        passwordField.setOnKeyPressed(this::handleEnterKey);
        usernameField.setOnKeyPressed(this::handleEnterKey);
        confirmPasswordField.setOnKeyPressed(this::handleEnterKey);

        // Style the sign-up button with hover effect
        signUpButton.setOnMouseEntered(e ->
                signUpButton.setStyle("-fx-background-color: #45a049; -fx-text-fill: white;"));
        signUpButton.setOnMouseExited(e ->
                signUpButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"));

        // Add tooltip to the sign-up button
        signUpButton.setTooltip(new Tooltip("Click to create account"));
    }


    private void handleEnterKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleSignUp(new ActionEvent());
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        // Show progress indicator and disable button to prevent multiple clicks
        signUpProgress.setVisible(true);
        signUpButton.setDisable(true);
        errorLabel.setText("");

        // Validate fields and process sign-up
        new Thread(() -> {
            try {
                Thread.sleep(800); // Simulate network delay

                Platform.runLater(() -> {
                    processSignUp();
                    signUpProgress.setVisible(false);
                    signUpButton.setDisable(false);
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() -> {
                    signUpProgress.setVisible(false);
                    signUpButton.setDisable(false);
                    showError("Sign-up process was interrupted");
                });
            }
        }).start();
    }

    private void processSignUp() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate input fields
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("All fields are required");
            return;
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }

        // Validate password strength
        if (password.length() < 6) {
            showError("Password must be at least 6 characters long");
            return;
        }

        try {
            // Check if username already exists
            if (databaseHandler.userExists(username)) {
                showError("Username already exists");
                return;
            }

            // Insert new user into database
            boolean success = databaseHandler.insertUser(username, password);

            if (success) {
                // Show success message and navigate back to login
                showSuccess("Account created successfully!");

                // Wait 2 seconds then go back to login screen
                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        Platform.runLater(() -> {
                            try {
                                handleBackToLogin();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                showError("Failed to create account. Please try again.");
            }
        } catch (SQLException | ClassNotFoundException e) {
            showError("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gpaconvert/login.fxml"));
            Parent root = loader.load();

            // Get the current stage
            Stage stage = (Stage) usernameField.getScene().getWindow();

            // Safety check for null stage
            if (stage == null) {
                System.err.println("Warning: Stage is null. Using fallback approach.");

                // Fallback approach: Create a new stage
                stage = new Stage();
                stage.setTitle("GPA Converter - Login");
            }

            // Set the scene and show the stage
            Scene scene = new Scene(root);
            stage.setScene(scene);

            // Add fade transition
            FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();

        } catch (IOException e) {
            showError("Error loading login screen: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void showError(String message) {
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
        errorLabel.setText(message);

        // Create fade-in effect for the error
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), errorLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    private void showSuccess(String message) {
        errorLabel.setStyle("-fx-text-fill: #2ecc71;");
        errorLabel.setText(message);

        // Create fade-in effect for the message
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), errorLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }
}