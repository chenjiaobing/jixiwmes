@echo off
echo ========================================
echo MES System Automated Test Setup
echo ========================================
echo.

cd /d "%~dp0"

echo [Step 1/3] Installing Puppeteer...
npm install --save-dev puppeteer

echo.
echo [Step 2/3] Installing Jest...
npm install --save-dev jest

echo.
echo [Step 3/3] Creating test directory...
if not exist "tests" mkdir tests

echo.
echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Run: node tests/auto-login-test.js
echo 2. Check reports in: tests/
echo.
pause
