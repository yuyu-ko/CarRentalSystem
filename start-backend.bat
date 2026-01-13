@echo off
echo Starting Car Rental System Backend...
echo.
echo Checking Java installation...
java -version
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    pause
    exit /b 1
)

echo.
echo Starting Spring Boot application with Gradle...
echo Backend will be available at http://localhost:8080
echo.
call gradlew.bat bootRun

pause
