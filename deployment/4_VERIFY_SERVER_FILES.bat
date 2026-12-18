@echo off
setlocal
cd /d "%~dp0"
title Verify Festival Disaster Server Files
echo Checking Paper, plugin and resource-pack SHA-256 hashes...
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0CHECK_SERVER_FILES.ps1"
if errorlevel 1 (
  echo.
  echo One or more files failed verification. Do not start the server until checked.
  pause
  exit /b 1
)
echo.
echo All critical files passed verification.
pause
