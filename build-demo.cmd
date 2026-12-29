@echo off
setlocal
cd /d "%~dp0"
pushd frontend
if not exist node_modules\.bin\vite.cmd (
  call npm ci --no-fund --no-audit
  if errorlevel 1 exit /b 1
)
call npm test
if errorlevel 1 exit /b 1
call npm run standalone
if errorlevel 1 exit /b 1
popd
pushd backend
call mvn -B -ntp -Pstandalone clean package
if errorlevel 1 exit /b 1
popd
if not exist release mkdir release
copy /y "backend\target-standalone\order-pay-system-1.0.0.jar" "release\PaySafe-Portal.jar"
if errorlevel 1 exit /b 1
echo Built release\PaySafe-Portal.jar
