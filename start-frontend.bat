@echo off
echo Starting Car Rental System Frontend...
echo.

if not exist "frontend\node_modules" (
    echo Installing dependencies...
    cd frontend
    call npm install
    if %errorlevel% neq 0 (
        echo ERROR: Failed to install dependencies
        pause
        exit /b 1
    )
    cd ..
)

echo.
echo Starting React development server...
echo Frontend will be available at http://localhost:3000
echo.
cd frontend
call npm start

pause
