@echo off
title ISSAE-Cnam Multimedia Library
echo ============================================
echo   ISSAE-Cnam Multimedia Library System
echo ============================================
echo.

:: Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java JDK 11 or higher
    pause
    exit /b 1
)

:: Set project directory
cd /d "%~dp0"

:: Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

:: Create data directory if it doesn't exist
if not exist "data" mkdir data

echo Compiling source files...
echo.

:: Use PowerShell to compile - handles paths with spaces correctly
powershell -ExecutionPolicy Bypass -Command "$files = Get-ChildItem -Path 'src' -Filter '*.java' -Recurse | ForEach-Object { '\"' + $_.FullName + '\"' }; $filesStr = $files -join ' '; Invoke-Expression \"javac -d bin -encoding UTF-8 $filesStr\""

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Starting application...
echo ============================================
echo.

:: Run the application
java -cp bin com.issae.library.ui.MainWindow

pause
