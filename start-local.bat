
@echo off

cd /d "%~dp0"

echo Starting Tomato Live...

set "DB_USERNAME=tomato"
set "DB_PASSWORD=tomato123"

set "RABBITMQ_USERNAME=guest"
set "RABBITMQ_PASSWORD=guest"

set "PAYMENT_WEBHOOK_SECRET=whsec_aiopen_r2_test"
set "EVAL_ENABLED=true"

if not defined JWT_SECRET (
    echo ERROR: JWT_SECRET is not configured.
    pause
    exit /b 1
)

echo Starting Docker containers...

docker compose up -d

if errorlevel 1 (
    echo ERROR: Docker startup failed.
    pause
    exit /b 1
)

echo Starting Spring Boot...

call mvnw.cmd spring-boot:run

pause
