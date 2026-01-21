package com.attendance.report;

import com.attendance.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportGenerator {
    public static class Summary {
        public String name;
        public String department;
        public int daysPresent;

        public Summary(String name, String department) {
            this.name = name; this.department = department; this.daysPresent = 0;
        }
    }

    public Map<Integer, Summary> generate(LocalDate start, LocalDate end) throws SQLException {
        String sql = "SELECT e.id AS eid, e.name, e.department, a.date"
                + " FROM attendance a JOIN employees e ON a.employee_id = e.id"
                + " WHERE date(a.date) BETWEEN ? AND ?";

        Map<Integer, Summary> map = new LinkedHashMap<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, start.toString());
            ps.setString(2, end.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("eid");
                    String name = rs.getString("name");
                    String dept = rs.getString("department");
                    String date = rs.getString("date");
                    map.putIfAbsent(id, new Summary(name, dept));
                    map.get(id).daysPresent += 1; // each attendance row => one day present
                }
            }
        }
        return map;
    }
}
