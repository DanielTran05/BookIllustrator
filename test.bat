@echo off
setlocal

echo ==========================================
echo  Running Book Illustrator Tests
echo ==========================================

echo.
echo [1/2] Running backend tests...
cd backend
call mvnw.cmd test
if errorlevel 1 exit /b 1

echo.
echo [2/2] Running frontend tests...
cd ..\frontend
call npm test -- --watchAll=false
if errorlevel 1 exit /b 1

echo.
echo All tests passed.
pause