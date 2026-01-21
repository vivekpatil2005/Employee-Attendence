@echo off
REM Compile and run web server without Maven (Windows)
if exist out rmdir /s /q out
mkdir out 2>nul
if exist sources.txt del sources.txt
javac -version >nul 2>&1
for /R "src\main\java" %%f in (*.java) do @echo "%%f">>sources.txt
javac -cp sqlite-jdbc-3.42.0.0.jar -d out @sources.txt
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%
start "Attendance Web" java -cp "out;sqlite-jdbc-3.42.0.0.jar" com.attendance.web.WebServer

