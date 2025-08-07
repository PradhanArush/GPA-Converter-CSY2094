package com.example.gpaconvert;

import com.example.gpaconvert.Database.DatabaseHandler;
import com.example.gpaconvert.Database.Const;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ViewSavedController {

    @FXML private TableView<StudentRecord> recordsTable;
    @FXML private TableColumn<StudentRecord, Integer> idColumn;
    @FXML private TableColumn<StudentRecord, String> nameColumn;
    @FXML private TableColumn<StudentRecord, String> addressColumn;
    @FXML private TableColumn<StudentRecord, String> termColumn;
    @FXML private TableColumn<StudentRecord, String> subject1Column;
    @FXML private TableColumn<StudentRecord, String> subject2Column;
    @FXML private TableColumn<StudentRecord, String> subject3Column;
    @FXML private TableColumn<StudentRecord, String> subject4Column;
    @FXML private TableColumn<StudentRecord, String> subject5Column;
    @FXML private TableColumn<StudentRecord, String> subject6Column;
    @FXML private TableColumn<StudentRecord, String> subject7Column;
    @FXML private TableColumn<StudentRecord, String> subject8Column;
    @FXML private TableColumn<StudentRecord, Double> gpaColumn;

    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private ObservableList<StudentRecord> recordsList = FXCollections.observableArrayList();
    private FilteredList<StudentRecord> filteredRecords;

    @FXML
    private void initialize() {
        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        termColumn.setCellValueFactory(new PropertyValueFactory<>("term"));
        subject1Column.setCellValueFactory(new PropertyValueFactory<>("subject1"));
        subject2Column.setCellValueFactory(new PropertyValueFactory<>("subject2"));
        subject3Column.setCellValueFactory(new PropertyValueFactory<>("subject3"));
        subject4Column.setCellValueFactory(new PropertyValueFactory<>("subject4"));
        subject5Column.setCellValueFactory(new PropertyValueFactory<>("subject5"));
        subject6Column.setCellValueFactory(new PropertyValueFactory<>("subject6"));
        subject7Column.setCellValueFactory(new PropertyValueFactory<>("subject7"));
        subject8Column.setCellValueFactory(new PropertyValueFactory<>("subject8"));
        gpaColumn.setCellValueFactory(new PropertyValueFactory<>("gpa"));

        // Format GPA column to show 2 decimal places
        gpaColumn.setCellFactory(column -> new TableCell<StudentRecord, Double>() {
            @Override
            protected void updateItem(Double gpa, boolean empty) {
                super.updateItem(gpa, empty);
                if (empty || gpa == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f", gpa));
                }
            }
        });

        // Setup search functionality
        filteredRecords = new FilteredList<>(recordsList, p -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredRecords.setPredicate(record -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (record.getStudentName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (record.getAddress().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (record.getTerm().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });

            updateRecordCount();
        });

        recordsTable.setItems(filteredRecords);

        // Load records from database
        loadRecords();
    }

    private void loadRecords() {
        recordsList.clear();

        DatabaseHandler dbHandler = new DatabaseHandler();
        try (Connection conn = dbHandler.getDbConnection()) {
            String query = "SELECT * FROM " + Const.STUDENT_GRADES_TABLE;
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                StudentRecord record = new StudentRecord(
                        rs.getInt(Const.STUDENT_ID),
                        rs.getString(Const.STUDENT_NAME),
                        rs.getString(Const.ADDRESS),
                        rs.getString(Const.TERM),
                        rs.getString(Const.SUBJECT_1),
                        rs.getString(Const.SUBJECT_2),
                        rs.getString(Const.SUBJECT_3),
                        rs.getString(Const.SUBJECT_4),
                        rs.getString(Const.SUBJECT_5),
                        rs.getString(Const.SUBJECT_6),  // NEW
                        rs.getString(Const.SUBJECT_7),  // NEW
                        rs.getString(Const.SUBJECT_8),  // NEW
                        rs.getDouble(Const.GPA)
                );
                recordsList.add(record);
            }

            updateRecordCount();

        } catch (SQLException | ClassNotFoundException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load records from database", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadRecords();
    }

    @FXML
    private void handleSearch() {
        // Already implemented via listener on searchField
    }

    @FXML
    private void handleBack() {
        try {
            // Close the current window
            Stage stage = (Stage) recordsTable.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not go back to the main form", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        StudentRecord selectedRecord = recordsTable.getSelectionModel().getSelectedItem();
        if (selectedRecord == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "No Record Selected", "Please select a record to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Record");
        confirmAlert.setContentText("Are you sure you want to delete this record?\nStudent: " + selectedRecord.getStudentName());

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Delete the record
            DatabaseHandler dbHandler = new DatabaseHandler();
            try (Connection conn = dbHandler.getDbConnection()) {
                String query = "DELETE FROM " + Const.STUDENT_GRADES_TABLE + " WHERE " + Const.STUDENT_ID + " = ?";
                PreparedStatement ps = conn.prepareStatement(query);
                ps.setInt(1, selectedRecord.getId());

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    recordsList.remove(selectedRecord);
                    updateRecordCount();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Record Deleted",
                            "The record has been successfully deleted.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Delete Failed", "Could not delete record",
                            "The record could not be deleted from the database.");
                }

            } catch (SQLException | ClassNotFoundException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not delete record", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleExport() {
        if (recordsList.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Records", "No Records to Export",
                    "There are no records to export to CSV.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Records to CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("student_records.csv");

        Stage stage = (Stage) recordsTable.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                // Write CSV header - Updated for 8 subjects
                writer.write("ID,Student Name,Address,Term,Subject 1,Subject 2,Subject 3,Subject 4,Subject 5,Subject 6,Subject 7,Subject 8,GPA\n");

                // Write data - Updated for 8 subjects
                for (StudentRecord record : filteredRecords) {
                    writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%.2f\n",
                            record.getId(),
                            escapeCsvField(record.getStudentName()),
                            escapeCsvField(record.getAddress()),
                            escapeCsvField(record.getTerm()),
                            escapeCsvField(record.getSubject1()),
                            escapeCsvField(record.getSubject2()),
                            escapeCsvField(record.getSubject3()),
                            escapeCsvField(record.getSubject4()),
                            escapeCsvField(record.getSubject5()),
                            escapeCsvField(record.getSubject6()),
                            escapeCsvField(record.getSubject7()),
                            escapeCsvField(record.getSubject8()),
                            record.getGpa()
                    ));
                }

                showAlert(Alert.AlertType.INFORMATION, "Export Successful", "Records Exported!",
                        "The records have been successfully exported");

            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Export Error", "Could not export records", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private String escapeCsvField(String field) {
        if (field == null) return "";
        return field.replace("\"", "\"\"");
    }

    private void updateRecordCount() {
        recordCountLabel.setText("Total Records: " + filteredRecords.size());
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}