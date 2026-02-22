package com.example.edusync.database;

import com.example.edusync.models.Club;
import com.example.edusync.models.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    // 1. Establish the connection to the SQLite database
    public Connection connect() {
        Connection conn = null;
        try {
            // Path to the database file we created in Step 2
            String url = "jdbc:sqlite:src/main/resources/database/EduSync.db";
            conn = DriverManager.getConnection(url);
            System.out.println("Connection to SQLite has been established.");
        } catch (SQLException e) {
            System.out.println("Database Connection Error: " + e.getMessage());
        }
        return conn;
    }

    // 2. Example Method: Fetch all clubs from the database
    public List<Club> getAllClubs() {
        List<Club> clubList = new ArrayList<>();
        String sql = "SELECT * FROM Clubs";

        // Try-with-resources ensures connections are closed automatically
        try (Connection conn = this.connect();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)){

            // Loop through the result set and create Java Objects
            while (rs.next()) {
                Club club = new Club(
                        rs.getInt("ClubID"),
                        rs.getString("ClubName"),
                        rs.getString("MeetingDay"),
                        rs.getInt("MaxCapacity")
                );
                clubList.add(club); // Add the object to our List
            }
        } catch (SQLException e) {
            System.out.println("Error fetching clubs: " + e.getMessage());
        }
        return clubList;
    }
    // 1. Check how many students are currently in a specific club
    public int getEnrollmentCount(int clubId) {
        String sql = "SELECT COUNT(*) AS total FROM Enrollments WHERE ClubID = ?";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, clubId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.out.println("Error counting enrollments: " + e.getMessage());
        }
        return 0;
    }

    // 2. Get a list of clubs a specific student is already enrolled in
    public List<Club> getStudentClubs(int studentId) {
        List<Club> studentClubs = new ArrayList<>();
        // An SQL JOIN to link the Enrollments table to the Clubs table
        String sql = "SELECT c.* FROM Clubs c INNER JOIN Enrollments e ON c.ClubID = e.ClubID WHERE e.StudentID = ?";

        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                studentClubs.add(new Club(rs.getInt("ClubID"), rs.getString("ClubName"), rs.getString("MeetingDay"), rs.getInt("MaxCapacity")));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching student clubs: " + e.getMessage());
        }
        return studentClubs;
    }

    // 3. Actually save the enrollment to the database
    public void enrollStudent(int studentId, int clubId) {
        String sql = "INSERT INTO Enrollments (StudentID, ClubID, EnrollmentDate) VALUES (?, ?, date('now'))";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, clubId);
            pstmt.executeUpdate();
            System.out.println("Success: Student enrolled!");
        } catch (SQLException e) {
            System.out.println("Error enrolling student: " + e.getMessage());
        }
    }
    // 4. Fetch all students in a specific club, sorted alphabetically by Last Name
    public List<Student> getStudentsInClub(int clubId) {
        List<Student> roster = new ArrayList<>();

        // SQL query joining Students and Enrollments, with an alphabetical sort
        String sql = "SELECT s.* FROM Students s " +
                "INNER JOIN Enrollments e ON s.StudentID = e.StudentID " +
                "WHERE e.ClubID = ? " +
                "ORDER BY s.LastName ASC, s.FirstName ASC";

        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clubId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Student student = new Student(
                        rs.getInt("StudentID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getInt("GradeLevel")
                );
                roster.add(student);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching roster: " + e.getMessage());
        }
        return roster;
    }

}
