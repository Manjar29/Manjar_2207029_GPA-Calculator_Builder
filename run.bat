@echo off
echo Starting GPA Calculator...
java -jar "%~dp0target\gpa-calculator-1.0-SNAPSHOT.jar"
if errorlevel 1 (
    echo.
    echo Error running application. Make sure Java 11 or higher is installed.
    pause
)
