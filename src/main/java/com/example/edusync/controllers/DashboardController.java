package com.example.edusync.controllers;

import com.example.edusync.database.DatabaseManager;
import com.example.edusync.models.Club;
import com.example.edusync.models.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class DashboardController {
    @FXML private javafx.scene.control.TextField studentIdInput;
    @FXML private javafx.scene.control.Label statusLabel;
    // Linking to the FXML components using their fx:id
    @FXML private TableView<Club> clubTable;
    @FXML private TableColumn<Club, Integer> colId;
    @FXML private TableColumn<Club, String> colName;
    @FXML private TableColumn<Club, String> colDay;
    @FXML private TableColumn<Club, Integer> colCapacity;

    private DatabaseManager dbManager = new DatabaseManager();

    // This method runs automatically when the FXML is loaded
    @FXML
    public void initialize() {
        // 1. Tell the columns which properties in the Club class to look for
        colId.setCellValueFactory(new PropertyValueFactory<>("clubId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("clubName"));
        colDay.setCellValueFactory(new PropertyValueFactory<>("meetingDay"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("maxCapacity"));

        // 2. Load the initial data
        loadClubData();
    }

    // Method to fetch data from SQLite and put it in the table
    @FXML
    public void loadClubData() {
        List<Club> clubsFromDB = dbManager.getAllClubs();

        // JavaFX requires an "ObservableList" to update the UI automatically
        ObservableList<Club> observableClubs = FXCollections.observableArrayList(clubsFromDB);
        clubTable.setItems(observableClubs);
    }
    @FXML
    public void handleEnrollment() {
        // 1. Get the selected club from the table and the typed Student ID
        Club selectedClub = clubTable.getSelectionModel().getSelectedItem();
        String studentIdText = studentIdInput.getText();

        if (selectedClub == null || studentIdText.isEmpty()) {
            statusLabel.setText("Error: Please select a club and enter a Student ID.");
            return;
        }

        int studentId = Integer.parseInt(studentIdText);

        // --- ALGORITHMIC VALIDATION ---

        // Rule 1: Capacity Check
        int currentEnrollment = dbManager.getEnrollmentCount(selectedClub.getClubId());
        if (currentEnrollment >= selectedClub.getMaxCapacity()) {
            statusLabel.setText("Error: " + selectedClub.getClubName() + " is at maximum capacity.");
            return;
        }

        // Rule 2: Schedule Conflict Check (Linear Search)
        List<Club> existingClubs = dbManager.getStudentClubs(studentId);
        for (Club existingClub : existingClubs) {
            if (existingClub.getMeetingDay().equalsIgnoreCase(selectedClub.getMeetingDay())) {
                statusLabel.setText("Error: Student has a schedule conflict on " + selectedClub.getMeetingDay() + "s.");
                return;
            }
        }

        // If it passes both rules, enroll the student!
        dbManager.enrollStudent(studentId, selectedClub.getClubId());
        statusLabel.setText("Success! Student " + studentId + " enrolled in " + selectedClub.getClubName());
    }
    @FXML
    public void handleExportRoster() {
        // 1. Get the club the user clicked on in the table
        Club selectedClub = clubTable.getSelectionModel().getSelectedItem();

        if (selectedClub == null) {
            statusLabel.setText("Error: Please select a club to export its roster.");
            return;
        }

        // 2. Ask the database for the alphabetical list of students
        List<Student> roster = dbManager.getStudentsInClub(selectedClub.getClubId());

        // 3. Create a dynamic file name (e.g., "Robotics_Roster.txt")
        String fileName = selectedClub.getClubName().replaceAll("\\s+", "") + "_Roster.txt";

        // 4. Use File I/O to write the data to a text file
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("=========================================\n");
            writer.write(" ROSTER FOR: " + selectedClub.getClubName().toUpperCase() + "\n");
            writer.write(" Meeting Day: " + selectedClub.getMeetingDay() + "\n");
            writer.write("=========================================\n\n");

            if (roster.isEmpty()) {
                writer.write("No students currently enrolled.\n");
            } else {
                for (Student s : roster) {
                    // Writes: "Doe, Jane (Grade 11) - ID: 101"
                    writer.write(s.getLastName() + ", " + s.getFirstName() +
                            " (Grade " + s.getGradeLevel() + ") - ID: " + s.getStudentId() + "\n");
                }
            }

            // Get the absolute path so we can tell the user exactly where the file was saved
            String fullPath = new File(fileName).getAbsolutePath();
            statusLabel.setText("Success! Roster exported to: " + fullPath);

        } catch (IOException e) {
            statusLabel.setText("Error writing file: " + e.getMessage());
        }
    }
}