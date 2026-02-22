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

    // 2. Fetch all clubs from the database WITH calculated enrollment counts
    public List<Club> getAllClubs() {
        List<Club> clubList = new ArrayList<>();

        // Advanced SQL: Left Join with Group By to calculate current enrollments
        String sql = "SELECT c.ClubID, c.ClubName, c.MeetingDay, c.MaxCapacity, COUNT(e.StudentID) AS CurrentEnrolled " +
                "FROM Clubs c " +
                "LEFT JOIN Enrollments e ON c.ClubID = e.ClubID " +
                "GROUP BY c.ClubID";

        try (Connection conn = this.connect();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)){

            while (rs.next()) {
                // Notice we are now using our NEW 5-parameter constructor!
                Club club = new Club(
                        rs.getInt("ClubID"),
                        rs.getString("ClubName"),
                        rs.getString("MeetingDay"),
                        rs.getInt("MaxCapacity"),
                        rs.getInt("CurrentEnrolled") // The calculated column
                );
                clubList.add(club);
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
    // 5. Fetch all students for the dropdown menu
    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String sql = "SELECT * FROM Students ORDER BY LastName ASC, FirstName ASC";

        try (Connection conn = this.connect();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)){

            while (rs.next()) {
                Student student = new Student(
                        rs.getInt("StudentID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getInt("GradeLevel")
                );
                studentList.add(student);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching students: " + e.getMessage());
        }
        return studentList;
    }
    // 6. Add a brand new student to the database
    public void addStudent(String firstName, String lastName, int gradeLevel) {
        String sql = "INSERT INTO Students (FirstName, LastName, GradeLevel) VALUES (?, ?, ?)";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setInt(3, gradeLevel);
            pstmt.executeUpdate();
            System.out.println("Success: New student added to database.");

        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
        }
    }
    // 7. Add a brand new club to the database
    public void addClub(String clubName, String meetingDay, int maxCapacity) {
        String sql = "INSERT INTO Clubs (ClubName, MeetingDay, MaxCapacity) VALUES (?, ?, ?)";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, clubName);
            pstmt.setString(2, meetingDay);
            pstmt.setInt(3, maxCapacity);
            pstmt.executeUpdate();
            System.out.println("Success: New club added to database.");

        } catch (SQLException e) {
            System.out.println("Error adding club: " + e.getMessage());
        }
    }

}
