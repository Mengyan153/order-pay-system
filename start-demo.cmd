@echo off
setlocal
cd /d "%~dp0"
curl.exe -fsS --max-time 2 http://127.0.0.1:8097/ 2>nul | findstr /C:"PaySafe" >nul
if not errorlevel 1 (
  start "" "http://127.0.0.1:8097/"
  exit /b 0
)
where java >nul 2>nul
if errorlevel 1 (
  echo Java 17 or newer is required.
  pause
  exit /b 1
)
if not exist "release\PaySafe-Portal.jar" (
  call build-demo.cmd
  if errorlevel 1 (
    pause
    exit /b 1
  )
)
echo PaySafe - local demo - http://127.0.0.1:8097/
echo Open this address after startup. Press Ctrl+C to stop.
echo This demo uses temporary data, reset on each launch.
java -jar "release\PaySafe-Portal.jar" --spring.profiles.active=demo --server.port=8097 --server.address=127.0.0.1
if errorlevel 1 pause
