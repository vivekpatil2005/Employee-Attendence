@echo off
REM Compile and run CLI without Maven (Windows)
javac -cp sqlite-jdbc-3.42.0.0.jar -d out "src\main\java\**\*.java"
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%
java -cp "out;sqlite-jdbc-3.42.0.0.jar" com.attendance.Main
