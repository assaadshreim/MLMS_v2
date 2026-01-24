@echo off
title Compile ISSAE-Cnam Multimedia Library
echo ============================================
echo   Compiling Multimedia Library System
echo ============================================
echo.

cd /d "%~dp0"

if not exist "bin" mkdir bin

echo Compiling source files...

:: Use PowerShell to compile - handles paths with spaces correctly
powershell -ExecutionPolicy Bypass -Command "$files = Get-ChildItem -Path 'src' -Filter '*.java' -Recurse | ForEach-Object { '\"' + $_.FullName + '\"' }; $filesStr = $files -join ' '; Invoke-Expression \"javac -d bin -encoding UTF-8 $filesStr\""

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed!
    del sources.txt 2>nul
    pause
    exit /b 1
)

del sources.txt 2>nul

echo.
echo ============================================
echo   Compilation successful!
echo ============================================
echo.
echo Run 'run.bat' to start the application.
pause
