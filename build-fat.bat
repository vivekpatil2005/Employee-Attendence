@echo off
REM Build a fat JAR by compiling sources and merging dependency classes
setlocal enabledelayedexpansion
if exist temp-fat rmdir /s /q temp-fat
mkdir temp-fat
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /R "src\main\java" %%f in (*.java) do @echo "%%f">>sources.txt
javac -cp sqlite-jdbc-3.42.0.0.jar -d out @sources.txt
if %ERRORLEVEL% neq 0 (
  echo Compilation failed
  exit /b %ERRORLEVEL%
)

xcopy out\* temp-fat /E /I /Q >nul

pushd temp-fat
jar xf ..\sqlite-jdbc-3.42.0.0.jar
popd

echo Main-Class: com.attendance.Main>manifest.txt
echo >>manifest.txt
jar cfm attendance-fat.jar manifest.txt -C temp-fat .
if %ERRORLEVEL% neq 0 (
  echo Failed to create fat jar
  exit /b %ERRORLEVEL%
)

echo Created attendance-fat.jar
del manifest.txt
if exist sources.txt del sources.txt
echo Done.
