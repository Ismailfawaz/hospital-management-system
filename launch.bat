@echo off
echo ========================================
echo Hospital Management System
echo ========================================
echo.

REM Change to script directory
cd /d "%~dp0"

REM Check if MySQL is running
tasklist /FI "IMAGENAME eq mysqld.exe" 2>NUL | find /I /N "mysqld.exe">NUL
if "%ERRORLEVEL%"=="0" (
    echo [OK] MySQL is running
) else (
    echo [WARNING] MySQL may not be running
)

echo.
echo Compiling application...
call compile_and_run.bat

echo.
echo ========================================
echo If the application didn't start properly,
echo check the output above for errors.
echo ========================================
echo.
pause

