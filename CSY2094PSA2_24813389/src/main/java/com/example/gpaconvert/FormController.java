package com.example.gpaconvert;

import com.example.gpaconvert.Database.DatabaseHandler;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.print.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FormController {

    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField termField;
    @FXML private GridPane subjectGrid;
    @FXML private Label gpaLabel;
    @FXML private Label statusLabel;

    private final List<TextField> subjectFields = new ArrayList<>();
    private final List<TextField> marksFields = new ArrayList<>();
    private double lastCalculatedGPA = -1;

    // Define the maximum number of subjects allowed
    private static final int MAX_SUBJECTS = 8;

    @FXML
    private void initialize() {
        // Set initial GPA label
        gpaLabel.setText("GPA: Not Calculated");

        // Add style for status label
        statusLabel.setStyle("-fx-font-weight: bold;");

        // Add first subject row
        addSubjectRow();

        // Add form validation listeners
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateForm();
            if (!newValue.trim().isEmpty()) {
                nameField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }
        });

        addressField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateForm();
            if (!newValue.trim().isEmpty()) {
                addressField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }
        });

        termField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateForm();
            if (!newValue.trim().isEmpty()) {
                termField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }
        });
    }

    private void validateForm() {
        // Clear status when user starts typing
        if (!statusLabel.getText().isEmpty()) {
            clearStatusWithFade();
        }

        // Reset field styling when user enters valid data
        if (!nameField.getText().trim().isEmpty()) {
            nameField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        }

        if (!addressField.getText().trim().isEmpty()) {
            addressField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        }

        if (!termField.getText().trim().isEmpty()) {
            termField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        }
    }

    @FXML
    private void addSubjectRow() {
        // Check if maximum number of subjects has been reached
        if (subjectFields.size() >= MAX_SUBJECTS) {
            showStatus("Maximum of " + MAX_SUBJECTS + " subjects allowed", "warning");
            return;
        }

        int row = subjectFields.size();

        // Create styled subject field
        TextField subjectField = new TextField();
        subjectField.setPromptText("Enter subject name");
        styleTextField(subjectField);

        // Create styled mark field
        TextField markField = new TextField();
        markField.setPromptText("Enter marks (0-100)");
        styleTextField(markField);

        // Add validation listener to mark field
        markField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                try {
                    double mark = Double.parseDouble(newValue);
                    if (mark < 0 || mark > 100) {
                        markField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                    } else {
                        markField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
                    }
                } catch (NumberFormatException e) {
                    markField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                }
            } else {
                markField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }
        });

        // Add validation listener to subject field
        subjectField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty()) {
                subjectField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }
        });

        subjectGrid.add(subjectField, 0, row);
        subjectGrid.add(markField, 1, row);

        subjectFields.add(subjectField);
        marksFields.add(markField);

        // Add a small animation when adding a row
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), subjectField);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        FadeTransition fadeIn2 = new FadeTransition(Duration.millis(500), markField);
        fadeIn2.setFromValue(0.0);
        fadeIn2.setToValue(1.0);
        fadeIn2.play();

        // Show message when approaching max subjects
        if (subjectFields.size() == MAX_SUBJECTS) {
            showStatus("Maximum number of subjects (" + MAX_SUBJECTS + ") reached", "info");
        }
    }

    private void styleTextField(TextField field) {
        field.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        GridPane.setHgrow(field, Priority.ALWAYS);
        field.setMaxWidth(Double.MAX_VALUE);
    }

    @FXML
    private void deleteSubjectRow() {
        int lastIndex = subjectFields.size() - 1;
        if (lastIndex >= 0) {
            TextField subjectField = subjectFields.remove(lastIndex);
            TextField markField = marksFields.remove(lastIndex);

            // Fade out animation before removing
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), subjectField);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            FadeTransition fadeOut2 = new FadeTransition(Duration.millis(300), markField);
            fadeOut2.setFromValue(1.0);
            fadeOut2.setToValue(0.0);

            fadeOut2.setOnFinished(e -> {
                subjectGrid.getChildren().removeAll(subjectField, markField);
            });

            fadeOut.play();
            fadeOut2.play();

            // Clear any "max subjects" messages
            if (statusLabel.getText().contains("Maximum number of subjects")) {
                clearStatusWithFade();
            }
        } else {
            showStatus("No more subject rows to remove", "error");
        }
    }

    @FXML
    private void calculateGPA() {
        double totalMarks = 0;
        int count = 0;
        boolean hasError = false;

        // Validation check
        for (int i = 0; i < marksFields.size(); i++) {
            TextField markField = marksFields.get(i);
            TextField subjectField = subjectFields.get(i);

            if (subjectField.getText().trim().isEmpty()) {
                subjectField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                hasError = true;
            } else {
                subjectField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            }

            try {
                if (!markField.getText().isEmpty()) {
                    double mark = Double.parseDouble(markField.getText());
                    if (mark < 0 || mark > 100) {
                        markField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                        hasError = true;
                    } else {
                        markField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
                        totalMarks += mark;
                        count++;
                    }
                } else {
                    markField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                    hasError = true;
                }
            } catch (NumberFormatException e) {
                markField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
                hasError = true;
            }
        }

        if (hasError) {
            showStatus("Please fix the highlighted errors", "error");
            return;
        }

        if (count > 0) {
            double gpa = totalMarks / (count * 20); // GPA out of 5
            lastCalculatedGPA = gpa;

            // Update GPA label with animation
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), gpaLabel);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            fadeOut.setOnFinished(e -> {
                gpaLabel.setText(String.format("GPA: %.2f / 5.0", gpa));

                // Set color based on GPA value
                if (gpa >= 4.0) {
                    gpaLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 18px;");
                } else if (gpa >= 3.0) {
                    gpaLabel.setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold; -fx-font-size: 18px;");
                } else if (gpa >= 2.0) {
                    gpaLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 18px;");
                } else {
                    gpaLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 18px;");
                }

                FadeTransition fadeIn = new FadeTransition(Duration.millis(200), gpaLabel);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });

            fadeOut.play();
            showStatus("GPA calculated successfully!", "success");

        } else {
            showStatus("Please enter marks for subjects", "error");
            lastCalculatedGPA = -1;
        }
    }

    @FXML
    private void saveToDatabase() {
        // Validate required fields
        if (nameField.getText().trim().isEmpty()) {
            nameField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
            showStatus("Please enter student name", "error");
            return;
        }

        if (addressField.getText().trim().isEmpty()) {
            addressField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
            showStatus("Please enter student address", "error");
            return;
        }

        if (termField.getText().trim().isEmpty()) {
            termField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
            showStatus("Please enter term", "error");
            return;
        }

        if (lastCalculatedGPA < 0) {
            showStatus("Please calculate GPA before saving", "error");
            return;
        }

        DatabaseHandler dbHandler = new DatabaseHandler();
        String name = nameField.getText();
        String address = addressField.getText();
        String term = termField.getText();
        String date = LocalDate.now().toString();

        StringBuilder subjects = new StringBuilder();
        StringBuilder marks = new StringBuilder();

        for (int i = 0; i < subjectFields.size(); i++) {
            String sub = subjectFields.get(i).getText();
            String mark = marksFields.get(i).getText();
            if (!sub.isEmpty() && !mark.isEmpty()) {
                subjects.append(sub).append(",");
                marks.append(mark).append(",");
            }
        }

        boolean saved = dbHandler.insertStudentGrade(name, address, term, date,
                subjects.toString(), marks.toString(), lastCalculatedGPA);

        if (saved) {
            showStatus("Saved to database with GPA: " + String.format("%.2f", lastCalculatedGPA), "success");

            // Reset fields after successful save
            resetFormFields();
        } else {
            showStatus("Failed to save to database", "error");
        }
    }

    private void resetFormFields() {
        // Clear form fields but keep student info
        for (TextField field : subjectFields) {
            field.clear();
            field.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        }

        for (TextField field : marksFields) {
            field.clear();
            field.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
        }

        // Reset GPA
        lastCalculatedGPA = -1;
        gpaLabel.setText("GPA: Not Calculated");
        gpaLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px;");
    }

    // NEW METHOD: Add view saved records functionality
    @FXML
    private void viewSavedRecords() {
        try {
            // Load the ViewSaved.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("view-saved.fxml"));
            Parent root = loader.load();

            Stage viewStage = new Stage();
            viewStage.setTitle("Saved Student Records");
            viewStage.setScene(new Scene(root));

            viewStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showStatus("Could not open saved records view: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void printGradeSheet() {
        if (lastCalculatedGPA < 0) {
            showStatus("Please calculate GPA before exporting", "error");
            return;
        }

        Printer printer = Printer.getDefaultPrinter();
        if (printer == null) {
            showStatus("No printer found. Exporting as preview", "warning");
            // Continue anyway to show preview
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(subjectGrid.getScene().getWindow())) {
            VBox printable = generateGradeSheetNode();
            boolean success = job.printPage(printable);
            if (success) {
                job.endJob();
                showStatus("Grade sheet exported successfully", "success");
            } else {
                showStatus("Failed to export grade sheet", "error");
            }
        }
    }

    private VBox generateGradeSheetNode() {
        VBox sheet = new VBox(10);
        sheet.setPadding(new Insets(30));
        sheet.setStyle("-fx-background-color: white;");

        Label header = new Label("Student Grade Report");
        header.setFont(Font.font("System", FontWeight.BOLD, 22));
        header.setStyle("-fx-underline: true;");
        header.setPadding(new Insets(0, 0, 20, 0));
        sheet.getChildren().add(header);

        // Student details
        VBox studentDetails = new VBox(8);
        studentDetails.getChildren().add(createInfoRow("Student Name:", nameField.getText()));
        studentDetails.getChildren().add(createInfoRow("Address:", addressField.getText()));
        studentDetails.getChildren().add(createInfoRow("Term:", termField.getText()));
        studentDetails.getChildren().add(createInfoRow("Date:", LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))));

        sheet.getChildren().add(studentDetails);

        // Add separator
        Separator separator = new Separator();
        separator.setPadding(new Insets(15, 0, 15, 0));
        sheet.getChildren().add(separator);

        // Subjects and marks table
        Label subjectsHeader = new Label("Subjects and Marks");
        subjectsHeader.setFont(Font.font("System", FontWeight.BOLD, 16));
        subjectsHeader.setPadding(new Insets(0, 0, 10, 0));
        sheet.getChildren().add(subjectsHeader);

        // Create table header
        HBox tableHeader = new HBox(10);
        Label subjectLabel = new Label("Subject");
        subjectLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        subjectLabel.setMinWidth(200);

        Label marksLabel = new Label("Marks");
        marksLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        marksLabel.setMinWidth(100);

        tableHeader.getChildren().addAll(subjectLabel, marksLabel);
        sheet.getChildren().add(tableHeader);

        // Add subject rows
        for (int i = 0; i < subjectFields.size(); i++) {
            if (!subjectFields.get(i).getText().isEmpty() && !marksFields.get(i).getText().isEmpty()) {
                HBox row = new HBox(10);

                Label subject = new Label(subjectFields.get(i).getText());
                subject.setMinWidth(200);

                Label mark = new Label(marksFields.get(i).getText());
                mark.setMinWidth(100);

                row.getChildren().addAll(subject, mark);
                sheet.getChildren().add(row);
            }
        }

        // Add separator before GPA
        Separator separator2 = new Separator();
        separator2.setPadding(new Insets(15, 0, 15, 0));
        sheet.getChildren().add(separator2);

        // GPA result
        Label gpaResult = new Label(String.format("GPA: %.2f / 5.0", lastCalculatedGPA));
        gpaResult.setFont(Font.font("System", FontWeight.BOLD, 18));
        gpaResult.setPadding(new Insets(5, 0, 0, 0));
        sheet.getChildren().add(gpaResult);

        return sheet;
    }

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(10);

        Label labelNode = new Label(label);
        labelNode.setFont(Font.font("System", FontWeight.BOLD, 14));
        labelNode.setMinWidth(120);

        Label valueNode = new Label(value);
        valueNode.setFont(Font.font("System", FontWeight.NORMAL, 14));

        row.getChildren().addAll(labelNode, valueNode);
        return row;
    }

    private void showStatus(String message, String type) {
        switch (type) {
            case "error":
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                break;
            case "success":
                statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                break;
            case "warning":
                statusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                break;
            case "info":
                statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                break;
            default:
                statusLabel.setStyle("-fx-text-fill: #34495e; -fx-font-weight: bold;");
        }

        statusLabel.setText(message);

        // Fade in animation for status
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), statusLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        // Auto-clear status after 5 seconds for success messages
        if (type.equals("success") || type.equals("info")) {
            new Thread(() -> {
                try {
                    Thread.sleep(5000);
                    Platform.runLater(this::clearStatusWithFade);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    private void clearStatusWithFade() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), statusLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> statusLabel.setText(""));
        fadeOut.play();
    }
}