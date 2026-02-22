package com.example.edusync.models;

public class Club {
    private int clubId;
    private String clubName;
    private String meetingDay;
    private int maxCapacity;
    private int currentEnrolled; // NEW FIELD

    // Original Constructor (used by our conflict checker)
    public Club(int clubId, String clubName, String meetingDay, int maxCapacity) {
        this.clubId = clubId;
        this.clubName = clubName;
        this.meetingDay = meetingDay;
        this.maxCapacity = maxCapacity;
        this.currentEnrolled = 0; // Default
    }

    // NEW OVERLOADED CONSTRUCTOR (used for our Dashboard Table)
    public Club(int clubId, String clubName, String meetingDay, int maxCapacity, int currentEnrolled) {
        this.clubId = clubId;
        this.clubName = clubName;
        this.meetingDay = meetingDay;
        this.maxCapacity = maxCapacity;
        this.currentEnrolled = currentEnrolled;
    }

    // Getters
    public int getClubId() { return clubId; }
    public String getClubName() { return clubName; }
    public String getMeetingDay() { return meetingDay; }
    public int getMaxCapacity() { return maxCapacity; }

    // NEW GETTER (Crucial for JavaFX to read the value!)
    public int getCurrentEnrolled() { return currentEnrolled; }

    @Override
    public String toString() {
        return clubName + " (" + meetingDay + ")";
    }
}