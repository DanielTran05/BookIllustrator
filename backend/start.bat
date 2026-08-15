@echo off
setlocal
echo ==========================================
echo  Starting Book Illustrator (Backend)
echo ==========================================

REM check .env
if not exist .env (
    echo [1/3] .env not found, copying from .env.example...
    copy .env.example .env
    echo [!] Please configure GEMINI_API_KEY in .env
) else (
    echo [1/3] Found existing .env file.
)

REM load .env
echo [2/4] Loading environment variables...
FOR /F "usebackq eol=# tokens=1,* delims==" %%A IN (".env") DO (
    set %%A=%%B
)

REM start Database container
echo [2/3] Starting database container...
docker compose up -d

REM run Spring Boot via Maven Wrapper Windows
echo [3/3] Starting Spring Boot application...
call mvnw.cmd spring-boot:run
pause