@echo off
setlocal
title CSS3100 - Cybersecurity Incident System
cd /d "%~dp0"
if not exist ".build" mkdir ".build"
echo Compiling the Java project...
javac -encoding UTF-8 -d ".build" "CybersecurityIncidentSystem.java"
if errorlevel 1 (
    echo Compilation failed. Make sure a JDK is installed and javac is on PATH.
    pause
    exit /b 1
)
java -cp ".build" CybersecurityIncidentSystem
echo.
pause
endlocal
