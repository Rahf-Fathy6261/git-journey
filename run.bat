@echo off
REM ===== Smart Quiz - double-click this file to start the app =====
cd /d "%~dp0"
REM remove an old design file from the first version, if it is still here
if exist user\Theme.java del /q user\Theme.java
if exist user\Theme.class del /q user\Theme.class
echo Compiling...
javac -encoding UTF-8 user\*.java user\ui\*.java
if errorlevel 1 (
  echo.
  echo There was an error. Check that Java JDK 11 or newer is installed: type  javac -version
  pause
  exit /b
)
echo Starting Smart Quiz...
java user.LoginScreen
