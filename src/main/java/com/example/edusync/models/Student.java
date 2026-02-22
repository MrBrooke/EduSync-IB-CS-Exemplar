package com.example.edusync.models;

public class Student {
    private int studentId;
    private String firstName;
    private String lastName;
    private int gradeLevel;

    // Constructor
    public Student(int studentId, String firstName, String lastName, int gradeLevel) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gradeLevel = gradeLevel;
    }

    // Getters
    public int getStudentId() { return studentId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public int getGradeLevel() { return gradeLevel; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setGradeLevel(int gradeLevel) { this.gradeLevel = gradeLevel; }

    // Helpful for displaying in lists later
    @Override
    public String toString() {
        return firstName + " " + lastName + " (Grade " + gradeLevel + ")";
    }
}
