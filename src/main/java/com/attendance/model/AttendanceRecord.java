package com.attendance.model;

import java.time.LocalDateTime;

public class AttendanceRecord {
    private int id;
    private int employeeId;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private String date; // YYYY-MM-DD

    public AttendanceRecord(int id, int employeeId, LocalDateTime checkIn, LocalDateTime checkOut, String date) {
        this.id = id;
        this.employeeId = employeeId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.date = date;
    }

    public int getId() { return id; }
    public int getEmployeeId() { return employeeId; }
    public LocalDateTime getCheckIn() { return checkIn; }
    public LocalDateTime getCheckOut() { return checkOut; }
    public String getDate() { return date; }
}
