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

import javafx.scene.control.ComboBox;

public class DashboardController {
    @FXML private ComboBox<Student> studentComboBox;
    @FXML private javafx.scene.control.Label statusLabel;
    // Linking to the FXML components using their fx:id
    @FXML private TableView<Club> clubTable;
    @FXML private TableColumn<Club, Integer> colId;
    @FXML private TableColumn<Club, String> colName;
    @FXML private TableColumn<Club, String> colDay;
    @FXML private TableColumn<Club, Integer> colCapacity;
    @FXML private TableColumn<Club, Integer> colCurrentEnrolled;
    // Master-Detail variables
    @FXML private javafx.scene.control.ListView<Student> rosterListView;

    // Tab 2 variables
    @FXML private javafx.scene.control.TextField newFirstName;
    @FXML private javafx.scene.control.TextField newLastName;
    @FXML private javafx.scene.control.TextField newGrade;
    @FXML private javafx.scene.control.Label studentStatusLabel;

    // Tab 3 variables
    @FXML private javafx.scene.control.TextField newClubName;
    @FXML private javafx.scene.control.TextField newMeetingDay;
    @FXML private javafx.scene.control.TextField newMaxCapacity;
    @FXML private javafx.scene.control.Label clubStatusLabel;

    private DatabaseManager dbManager = new DatabaseManager();

    // This method runs automatically when the FXML is loaded
    @FXML
    public void initialize() {
        // 1. Setup Table Columns
        colName.setCellValueFactory(new PropertyValueFactory<>("clubName"));
        colDay.setCellValueFactory(new PropertyValueFactory<>("meetingDay"));
        colCurrentEnrolled.setCellValueFactory(new PropertyValueFactory<>("currentEnrolled"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("maxCapacity"));

        // 2. Load Initial Data
        loadData();

        // 3. THE MASTER-DETAIL LISTENER
        // This "listens" for the user to click a row in the Club table
        clubTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Fetch the students for the clicked club and put them in the ListView
                List<Student> roster = dbManager.getStudentsInClub(newValue.getClubId());
                rosterListView.setItems(FXCollections.observableArrayList(roster));
            }
        });
    }

    // Method to fetch data from SQLite and put it in the table
    // Unified method to refresh all data on the screen
    @FXML
    public void loadData() {
        // 1. Fetch and load the Clubs into the TableView
        List<Club> clubsFromDB = dbManager.getAllClubs();
        clubTable.setItems(FXCollections.observableArrayList(clubsFromDB));

        // 2. Fetch and load the Students into the ComboBox
        List<Student> studentsFromDB = dbManager.getAllStudents();
        studentComboBox.setItems(FXCollections.observableArrayList(studentsFromDB));
    }
    @FXML
    public void handleEnrollment() {
        // 1. Get the selected club AND the selected student directly from the UI
        Club selectedClub = clubTable.getSelectionModel().getSelectedItem();
        Student selectedStudent = studentComboBox.getSelectionModel().getSelectedItem();

        // 2. Validation: Ensure the user actually clicked on both!
        if (selectedClub == null || selectedStudent == null) {
            statusLabel.setText("Error: Please select both a club and a student from the lists.");
            return;
        }

        // 3. Extract the ID directly from the Object
        int studentId = selectedStudent.getStudentId();

        // --- ALGORITHMIC VALIDATION ---

        // Rule 1: Capacity Check
        int currentEnrollment = dbManager.getEnrollmentCount(selectedClub.getClubId());
        if (currentEnrollment >= selectedClub.getMaxCapacity()) {
            statusLabel.setText("Error: " + selectedClub.getClubName() + " is at maximum capacity.");
            return;
        }

        // Rule 2 & 3: Already Enrolled OR Schedule Conflict
        List<Club> existingClubs = dbManager.getStudentClubs(studentId);

        for (Club existingClub : existingClubs) {
            // Check A: Is the student already in THIS exact club?
            if (existingClub.getClubId() == selectedClub.getClubId()) {
                statusLabel.setText("Error: Student is already enrolled in " + selectedClub.getClubName() + ".");
                return;
            }

            // Check B: If not the same club, do the days conflict?
            if (existingClub.getMeetingDay().equalsIgnoreCase(selectedClub.getMeetingDay())) {
                statusLabel.setText("Error: Conflict! Student is already in " + existingClub.getClubName() + " on " + selectedClub.getMeetingDay() + "s.");
                return;
            }
        }

        // 1. Save the index of the club the user currently has selected
        int selectedIndex = clubTable.getSelectionModel().getSelectedIndex();

        // 2. If it passes all rules, enroll the student!
        dbManager.enrollStudent(studentId, selectedClub.getClubId());
        statusLabel.setText("Success! Student " + selectedStudent.getFirstName() + " enrolled in " + selectedClub.getClubName());

        // 3. Refresh the underlying data (This updates the 'Enrolled' count in the main table)
        loadData();

        // 4. Re-select the exact same row the user was looking at.
        // Because of the ChangeListener we wrote earlier, this automatically triggers the Roster ListView to refresh!
        clubTable.getSelectionModel().select(selectedIndex);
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
    @FXML
    public void handleCreateStudent() {
        String fName = newFirstName.getText();
        String lName = newLastName.getText();
        String gradeText = newGrade.getText();

        if (fName.isEmpty() || lName.isEmpty() || gradeText.isEmpty()) {
            studentStatusLabel.setText("Error: All fields are required.");
            return;
        }

        try {
            int grade = Integer.parseInt(gradeText);
            dbManager.addStudent(fName, lName, grade);
            studentStatusLabel.setText("Success! " + fName + " added.");

            // Clear the form
            newFirstName.clear();
            newLastName.clear();
            newGrade.clear();

            // Refresh the application data so the new student appears in the Dropdown!
            loadData();

        } catch (NumberFormatException e) {
            studentStatusLabel.setText("Error: Grade must be a number.");
        }
    }
    @FXML
    public void handleCreateClub() {
        String cName = newClubName.getText();
        String mDay = newMeetingDay.getText();
        String capText = newMaxCapacity.getText();

        if (cName.isEmpty() || mDay.isEmpty() || capText.isEmpty()) {
            clubStatusLabel.setText("Error: All fields are required.");
            return;
        }

        try {
            int capacity = Integer.parseInt(capText);

            // Add to database
            dbManager.addClub(cName, mDay, capacity);
            clubStatusLabel.setText("Success! " + cName + " added.");

            // Clear the form for the next entry
            newClubName.clear();
            newMeetingDay.clear();
            newMaxCapacity.clear();

            // CRUCIAL: Refresh the data so the new club instantly appears in the main table!
            loadData();

        } catch (NumberFormatException e) {
            clubStatusLabel.setText("Error: Max Capacity must be a whole number.");
        }
    }
}