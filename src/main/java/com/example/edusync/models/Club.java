package com.example.edusync.models;

public class Club {
    private int clubId;
    private String clubName;
    private String meetingDay;
    private int maxCapacity;

    public Club(int clubId, String clubName, String meetingDay, int maxCapacity) {
        this.clubId = clubId;
        this.clubName = clubName;
        this.meetingDay = meetingDay;
        this.maxCapacity = maxCapacity;
    }

    public int getClubId() { return clubId; }
    public String getClubName() { return clubName; }
    public String getMeetingDay() { return meetingDay; }
    public int getMaxCapacity() { return maxCapacity; }

    @Override
    public String toString() {
        return clubName + " (" + meetingDay + ")";
    }
}
