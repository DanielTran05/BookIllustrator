@echo off
setlocal

echo ==========================================
echo  Starting Book Illustrator (Windows)
echo ==========================================

if not exist "%~dp0.env" (
    echo [1/3] .env not found, copying from .env.example...
    copy "%~dp0.env.example" "%~dp0.env" >nul
    echo [!] Please configure GEMINI_API_KEY in .env
    exit /b 1
) else (
    echo [1/3] Found existing .env file.
)

echo [2/3] Starting database container...
docker compose up -d --remove-orphans

echo Waiting for database to be fully ready...
timeout /t 5 /nobreak >nul

echo [3/3] Launching Backend and Frontend...

start "Book Illustrator Backend" cmd /k "cd /d %~dp0backend && start.bat"

timeout /t 3 /nobreak >nul

start "Book Illustrator Frontend" cmd /k "cd /d %~dp0frontend && start.bat"

echo.
echo Application stack successfully launched!
echo Backend: http://localhost:8080
echo Frontend: http://localhost:3000
pause