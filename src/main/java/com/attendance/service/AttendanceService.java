package com.attendance.service;

import com.attendance.db.Database;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {
    private static final DateTimeFormatter TS = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public AttendanceService() throws SQLException {
        Database.init();
    }

    public int addEmployee(String name, String department) throws SQLException {
        String sql = "INSERT INTO employees(name, department) VALUES(?, ?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, department);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public List<String> listEmployees() throws SQLException {
        String sql = "SELECT id, name, department FROM employees";
        List<String> out = new ArrayList<>();
        try (Connection c = Database.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                out.add(rs.getInt("id") + ": " + rs.getString("name") + " (" + rs.getString("department") + ")");
            }
        }
        return out;
    }

    public boolean checkIn(int employeeId) throws SQLException {
        String today = LocalDate.now().toString();
        String sql = "INSERT INTO attendance(employee_id, check_in, date) VALUES(?, ?, ?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setString(2, LocalDateTime.now().format(TS));
            ps.setString(3, today);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean checkOut(int employeeId) throws SQLException {
        String sql = "UPDATE attendance SET check_out = ? WHERE employee_id = ? AND check_out IS NULL";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().format(TS));
            ps.setInt(2, employeeId);
            int updated = ps.executeUpdate();
            return updated > 0;
        }
    }
}
