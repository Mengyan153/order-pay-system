@echo off
setlocal
cd /d "%~dp0"
echo PaySafe PC - Client http://127.0.0.1:8098/ - Admin http://127.0.0.1:8098/admin.html
echo Temporary demo data. Press Ctrl+C to stop.
java -jar PaySafe-PC.jar --spring.profiles.active=demo --server.port=8098 --server.address=127.0.0.1
if errorlevel 1 pause
