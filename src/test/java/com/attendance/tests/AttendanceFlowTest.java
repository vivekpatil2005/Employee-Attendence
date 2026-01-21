package com.attendance.tests;

import com.attendance.report.ReportGenerator;
import com.attendance.service.AttendanceService;

import java.io.File;
import java.time.LocalDate;
import java.util.Map;

public class AttendanceFlowTest {
    public static void main(String[] args) throws Exception {
        File db = new File("attendance.db");
        if (db.exists()) db.delete();

        AttendanceService svc = new AttendanceService();
        int id = svc.addEmployee("Alice", "Dev");
        if (id <= 0) { System.err.println("addEmployee failed"); System.exit(2); }

        if (!svc.checkIn(id)) { System.err.println("checkIn failed"); System.exit(3); }
        if (!svc.checkOut(id)) { System.err.println("checkOut failed"); System.exit(4); }

        ReportGenerator rg = new ReportGenerator();
        Map<Integer, ReportGenerator.Summary> report = rg.generate(LocalDate.now(), LocalDate.now());
        if (!report.containsKey(id) || report.get(id).daysPresent != 1) {
            System.err.println("Report mismatch: " + report);
            System.exit(5);
        }

        System.out.println("ALL TESTS PASSED");
    }
}
