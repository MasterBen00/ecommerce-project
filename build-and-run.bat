@echo off
echo 🚀 Starting automated build and run process...

REM Stop any running containers first
echo [INFO] Stopping any existing containers...
docker-compose down

REM Clean up any existing images to force rebuild
echo [INFO] Removing existing images to force rebuild...
docker-compose down --rmi all

REM Build all services
echo [INFO] Building all services...

echo [INFO] Building API Gateway...
cd api-gateway
call gradlew.bat build -x test
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to build API Gateway
    exit /b 1
)
cd ..

echo [INFO] Building User Service...
cd user-service
call gradlew.bat build -x test
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to build User Service
    exit /b 1
)
cd ..

echo [INFO] Building Product Service...
cd product-service
call gradlew.bat build -x test
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to build Product Service
    exit /b 1
)
cd ..

echo [INFO] Building Log Receiver Service...
cd log-receiver-service
call gradlew.bat build -x test
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to build Log Receiver Service
    exit /b 1
)
cd ..

echo [INFO] Building Order Service...
cd order-service
if exist requirements.txt (
    echo [SUCCESS] Order Service requirements.txt found!
) else (
    echo [ERROR] Order Service requirements.txt not found
    exit /b 1
)
cd ..

echo [SUCCESS] All services built successfully!

REM Run docker-compose
echo [INFO] Starting all services with docker-compose...
docker-compose up -d
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to start services with docker-compose
    exit /b 1
)

echo [SUCCESS] All services started successfully!
echo [INFO] Services are running on:
echo   - API Gateway: http://localhost:8000
echo   - User Service: http://localhost:8081
echo   - Product Service: http://localhost:8082
echo   - Order Service: http://localhost:8084
echo   - Log Receiver Service: http://localhost:8083
echo.
echo [INFO] You can test the services with:
echo   - API Gateway test: curl http://localhost:8000/test
echo   - User Service test: curl http://localhost:8081/test
echo   - Product Service test: curl http://localhost:8082/test
echo   - Order Service test: curl http://localhost:8084/test
echo.
echo [INFO] To view logs: docker-compose logs -f
echo [INFO] To stop services: docker-compose down

pause 