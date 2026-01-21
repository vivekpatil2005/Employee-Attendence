# Employee Attendance System

Simple Java CLI application to track employee check-in/check-out and generate attendance reports.

Build & run

Option A — using Maven (recommended if Maven is installed):

```powershell
mvn package
java -jar target/employee-attendance-1.0-SNAPSHOT-shaded.jar
```

Option B — without Maven (Windows): use the provided scripts which compile with `javac` and run with `java`.

```powershell
.\run-cli.bat    # runs CLI
.\run-web.bat    # starts webserver at http://localhost:8080/
```

Data
- The application creates `attendance.db` in the working directory (SQLite).

Web UI
- Visit `http://localhost:8080/` after starting the web server.

Quick API examples (curl):

```bash
# list employees
curl http://localhost:8080/api/employees

# add employee
curl -X POST -H "Content-Type: application/json" -d '{"name":"Bob","department":"HR"}' http://localhost:8080/api/employees

# check-in
curl -X POST -H "Content-Type: application/json" -d '{"employeeId":"1"}' http://localhost:8080/api/checkin

# report
curl "http://localhost:8080/api/report?start=2026-01-01&end=2026-12-31"
```

Notes
- The project includes a simple test harness at `src/test/java/com/attendance/tests/AttendanceFlowTest.java` and JUnit is configured in `pom.xml`.
- Use `mvn test` to run tests when Maven is available.
