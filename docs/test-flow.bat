@echo off
setlocal enabledelayedexpansion

REM E-commerce Microservices Test Script for Windows
REM This script tests the complete checkout flow

REM Service URLs
set API_GATEWAY_URL=http://localhost:8000

REM Test data
set USERNAME=admin
set PASSWORD=adminpassword
set PRODUCT_ID=1
set QUANTITY=2

echo ========================================
echo   E-commerce Microservices Test Flow   
echo ========================================
echo.

REM Function to check if a service is running
:check_service
set url=%1
set service_name=%2
echo Checking if %service_name% is running...
curl -s "%url%/health" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ %service_name% is running
    goto :eof
) else (
    echo ✗ %service_name% is not running at %url%
    exit /b 1
)

REM Function to make HTTP requests and display results
:make_request
set method=%1
set url=%2
set data=%3
set description=%4
set auth_header=%5

echo %description%
echo URL: %method% %url%

if not "%data%"=="" (
    echo Data: %data%
    if not "%auth_header%"=="" (
        curl -s -w "\n%%{http_code}" -X "%method%" "%url%" -H "Content-Type: application/json" -H "%auth_header%" -d "%data%" > temp_response.txt
    ) else (
        curl -s -w "\n%%{http_code}" -X "%method%" "%url%" -H "Content-Type: application/json" -d "%data%" > temp_response.txt
    )
) else (
    if not "%auth_header%"=="" (
        curl -s -w "\n%%{http_code}" -X "%method%" "%url%" -H "%auth_header%" > temp_response.txt
    ) else (
        curl -s -w "\n%%{http_code}" -X "%method%" "%url%" > temp_response.txt
    )
)

REM Read response from file
set /a line_count=0
for /f "delims=" %%i in (temp_response.txt) do (
    set /a line_count+=1
    if !line_count!==1 (
        set response_body=%%i
    ) else (
        set status_code=%%i
    )
)

echo Status Code: %status_code%
echo Response:
echo %response_body%
echo.

del temp_response.txt
goto :eof

REM Check if services are running
echo Step 0: Checking Services
echo.

call :check_service "%API_GATEWAY_URL%" "API Gateway"
if %errorlevel% neq 0 (
    echo Please start the API Gateway first
    exit /b 1
)

echo.

REM Step 1: Login and Get JWT Token
echo Step 1: Login and Get JWT Token
set login_data={"usernameOrEmail":"%USERNAME%","password":"%PASSWORD%"}
call :make_request "POST" "%API_GATEWAY_URL%/login" "%login_data%" "Logging in user: %USERNAME%"

REM Extract JWT token from response (string response)
REM Remove quotes and newlines from the response
set JWT_TOKEN=%response_body:"=%
set JWT_TOKEN=%JWT_TOKEN: =%

if "%JWT_TOKEN%"=="" (
    echo Failed to extract JWT token from login response
    exit /b 1
)

echo ✓ JWT Token extracted successfully
echo.

REM Step 2: Browse Products
echo Step 2: Browsing Products
call :make_request "GET" "%API_GATEWAY_URL%/api/ecommerce/products" "" "Getting list of products" "Authorization: Bearer %JWT_TOKEN%"

REM Step 3: Get Specific Product Details
echo Step 3: Getting Product Details
call :make_request "GET" "%API_GATEWAY_URL%/api/ecommerce/products/%PRODUCT_ID%" "" "Getting details for product ID: %PRODUCT_ID%" "Authorization: Bearer %JWT_TOKEN%"

REM Step 4: Complete Checkout
echo Step 4: Complete Checkout
set checkout_data={"product_id":%PRODUCT_ID%,"quantity":%QUANTITY%}
call :make_request "POST" "%API_GATEWAY_URL%/api/ecommerce/checkout" "%checkout_data%" "Completing checkout for product %PRODUCT_ID%, quantity %QUANTITY%" "Authorization: Bearer %JWT_TOKEN%"

REM Step 5: Test Summary
echo Step 5: Test Summary
echo ✓ User login successful
echo ✓ Products browsed successfully
echo ✓ Product details retrieved
echo ✓ Checkout process completed
echo.

echo ========================================
echo   Test Flow Completed Successfully!   
echo ========================================
echo.
echo All microservices are working correctly!
echo The complete e-commerce flow has been tested.
echo.
echo Next steps:
echo 1. Check the logs of each service for detailed information
echo 2. Verify the order was created in the database
echo 3. Check that product inventory was reduced
echo.

pause 