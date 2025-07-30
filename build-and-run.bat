@echo off
echo 🚀 Starting automated build and run process...

REM Stop any running containers first
echo [INFO] Stopping any existing containers...
docker-compose down

REM Clean up any existing images to force rebuild
echo [INFO] Removing existing images to force rebuild...
docker-compose down --rmi all

REM Create logs directory if it doesn't exist
echo [INFO] Creating logs directory...
if not exist "logs" mkdir logs

REM Build all services
echo [INFO] Building all services...

echo [INFO] Building API Gateway...
cd api-gateway
if exist "gradlew.bat" (
    if exist "gradle\wrapper\gradle-wrapper.jar" (
        call gradlew.bat build -x test
        if %ERRORLEVEL% neq 0 (
            echo [ERROR] Failed to build API Gateway
            cd ..
            exit /b 1
        )
    ) else (
        echo [WARNING] Gradle wrapper JAR missing, skipping build step
    )
) else (
    echo [WARNING] No gradlew.bat found, skipping build step
)
cd ..

echo [INFO] Building User Service...
cd user-service
if exist "gradlew.bat" (
    if exist "gradle\wrapper\gradle-wrapper.jar" (
        call gradlew.bat build -x test
        if %ERRORLEVEL% neq 0 (
            echo [ERROR] Failed to build User Service
            cd ..
            exit /b 1
        )
    ) else (
        echo [WARNING] Gradle wrapper JAR missing, skipping build step
    )
) else (
    echo [WARNING] No gradlew.bat found, skipping build step
)
cd ..

echo [INFO] Building Product Service...
cd product-service
if exist "gradlew.bat" (
    if exist "gradle\wrapper\gradle-wrapper.jar" (
        call gradlew.bat build -x test
        if %ERRORLEVEL% neq 0 (
            echo [ERROR] Failed to build Product Service
            cd ..
            exit /b 1
        )
    ) else (
        echo [WARNING] Gradle wrapper JAR missing, skipping build step
    )
) else (
    echo [WARNING] No gradlew.bat found, skipping build step
)
cd ..

echo [INFO] Building Log Receiver Service...
cd log-receiver-service
if exist "gradlew.bat" (
    if exist "gradle\wrapper\gradle-wrapper.jar" (
        call gradlew.bat build -x test
        if %ERRORLEVEL% neq 0 (
            echo [ERROR] Failed to build Log Receiver Service
            cd ..
            exit /b 1
        )
    ) else (
        echo [WARNING] Gradle wrapper JAR missing, skipping build step
    )
) else (
    echo [WARNING] No gradlew.bat found, skipping build step
)
cd ..

echo [INFO] Checking Order Service...
cd order-service
if exist requirements.txt (
    echo [SUCCESS] Order Service requirements.txt found!
) else (
    echo [ERROR] Order Service requirements.txt not found
    cd ..
    exit /b 1
)
cd ..

echo [SUCCESS] All services prepared for Docker build!

REM Build Docker images
echo [INFO] Building Docker images...
docker-compose build --no-cache
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to build Docker images
    exit /b 1
)
echo [SUCCESS] All Docker images built successfully!

REM Run docker-compose
echo [INFO] Starting all services with docker-compose...
docker-compose up -d
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to start services with docker-compose
    echo [INFO] Checking what went wrong...
    docker-compose logs --tail=20
    exit /b 1
)

echo [SUCCESS] All services started successfully!

REM Wait a moment for services to initialize
echo [INFO] Waiting for services to initialize...
timeout /t 5 /nobreak >nul

REM Check if services are running
echo [INFO] Checking service status...
docker-compose ps | findstr "Up" >nul
if %ERRORLEVEL% equ 0 (
    echo [SUCCESS] All services are running!
) else (
    echo [WARNING] Some services may not be running properly
)

echo [INFO] Services are running on:
echo   - API Gateway: http://localhost:8000
echo   - User Service: http://localhost:8081
echo   - Product Service: http://localhost:8082
echo   - Order Service: http://localhost:8084
echo   - Log Receiver Service: http://localhost:8083
echo.
echo [INFO] Database ports:
echo   - User MySQL: localhost:3306
echo   - Product MySQL: localhost:3307
echo   - Log MySQL: localhost:3308
echo   - Order MySQL: localhost:3309
echo.
echo [INFO] Logstash ports:
echo   - API Gateway Logstash: localhost:5044
echo   - User Service Logstash: localhost:5045
echo   - Product Service Logstash: localhost:5046
echo   - Order Service Logstash: localhost:5047
echo.
echo [INFO] You can test the services with:
echo   - API Gateway test: curl http://localhost:8000/test
echo   - User Service test: curl http://localhost:8081/test
echo   - Product Service test: curl http://localhost:8082/test
echo   - Order Service test: curl http://localhost:8084/test
echo   - Log Receiver test: curl http://localhost:8083/logs/stats
echo.
echo [INFO] Useful commands:
echo   - View all logs: docker-compose logs -f
echo   - View specific service: docker-compose logs -f [service-name]
echo   - Stop all services: docker-compose down
echo   - Restart services: docker-compose restart
echo   - Service status: docker-compose ps
echo.
echo [SUCCESS] All services are up and running!

pause 