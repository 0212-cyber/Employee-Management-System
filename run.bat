@echo off
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    echo JDK not found. Install JDK 21 from https://adoptium.net and tick "Add to PATH". Then try again.
    pause
    exit /b 1
)
javac *.java
if errorlevel 1 (
    pause
    exit /b 1
)
java Main
