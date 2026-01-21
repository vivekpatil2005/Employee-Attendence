package com.attendance;

import com.attendance.report.ReportGenerator;
import com.attendance.service.AttendanceService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            AttendanceService svc = new AttendanceService();
            Scanner sc = new Scanner(System.in);
            while (true) {
                System.out.println("\nEmployee Attendance System - Menu");
                System.out.println("1) Add employee");
                System.out.println("2) List employees");
                System.out.println("3) Check-in");
                System.out.println("4) Check-out");
                System.out.println("5) Generate report");
                System.out.println("0) Exit");
                System.out.print("Select: ");
                String sel = sc.nextLine().trim();
                if (sel.equals("0")) break;
                switch (sel) {
                    case "1":
                        System.out.print("Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Department: ");
                        String dept = sc.nextLine().trim();
                        int id = svc.addEmployee(name, dept);
                        System.out.println("Added employee id=" + id);
                        break;
                    case "2":
                        for (String e : svc.listEmployees()) System.out.println(e);
                        break;
                    case "3":
                        System.out.print("Employee id to check-in: ");
                        int inId = Integer.parseInt(sc.nextLine().trim());
                        if (svc.checkIn(inId)) System.out.println("Checked in."); else System.out.println("Check-in failed.");
                        break;
                    case "4":
                        System.out.print("Employee id to check-out: ");
                        int outId = Integer.parseInt(sc.nextLine().trim());
                        if (svc.checkOut(outId)) System.out.println("Checked out."); else System.out.println("Check-out failed or no open session.");
                        break;
                    case "5":
                        System.out.print("Start date (YYYY-MM-DD): ");
                        LocalDate start = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("End date (YYYY-MM-DD): ");
                        LocalDate end = LocalDate.parse(sc.nextLine().trim());
                        ReportGenerator rg = new ReportGenerator();
                        Map<Integer, ReportGenerator.Summary> report = rg.generate(start, end);
                        System.out.println("Report from " + start + " to " + end + ":");
                        for (Map.Entry<Integer, ReportGenerator.Summary> en : report.entrySet()) {
                            ReportGenerator.Summary s = en.getValue();
                            System.out.println(en.getKey() + ": " + s.name + " (" + s.department + ") - Days present: " + s.daysPresent);
                        }
                        break;
                    default:
                        System.out.println("Unknown option");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Database error: " + ex.getMessage());
        }
    }
}
