package com.attendance.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:attendance.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            String createEmployees = "CREATE TABLE IF NOT EXISTS employees ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "department TEXT"
                    + ");";

            String createAttendance = "CREATE TABLE IF NOT EXISTS attendance ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "employee_id INTEGER NOT NULL,"
                    + "check_in TEXT,"
                    + "check_out TEXT,"
                    + "date TEXT NOT NULL," // YYYY-MM-DD
                    + "FOREIGN KEY(employee_id) REFERENCES employees(id)"
                    + ");";

            stmt.execute(createEmployees);
            stmt.execute(createAttendance);
        }
    }
}
