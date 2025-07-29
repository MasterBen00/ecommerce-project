# PowerShell script for automated build and run
Write-Host "🚀 Starting automated build and run process..." -ForegroundColor Cyan

# Function to print colored output
function Write-Status {
    param([string]$Message)
    Write-Host "[INFO] $Message" -ForegroundColor Blue
}

function Write-Success {
    param([string]$Message)
    Write-Host "[SUCCESS] $Message" -ForegroundColor Green
}

function Write-Warning {
    param([string]$Message)
    Write-Host "[WARNING] $Message" -ForegroundColor Yellow
}

function Write-Error {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

# Function to build a service
function Build-Service {
    param(
        [string]$ServiceName,
        [string]$ServicePath
    )
    
    Write-Status "Building $ServiceName..."
    Push-Location $ServicePath
    
    try {
        if (Test-Path ".\gradlew.bat") {
            $result = & ".\gradlew.bat" build -x test
        } else {
            $result = & ".\gradlew" build -x test
        }
        
        if ($LASTEXITCODE -eq 0) {
            Write-Success "$ServiceName built successfully!"
        } else {
            Write-Error "Failed to build $ServiceName"
            exit 1
        }
    }
    catch {
        Write-Error "Failed to build $ServiceName : $_"
        exit 1
    }
    finally {
        Pop-Location
    }
}

# Stop any running containers first
Write-Status "Stopping any existing containers..."
docker-compose down

# Clean up any existing images to force rebuild
Write-Status "Removing existing images to force rebuild..."
docker-compose down --rmi all

# Build all services
Write-Status "Building all services..."

# Build API Gateway
Build-Service "API Gateway" ".\api-gateway"

# Build User Service
Build-Service "User Service" ".\user-service"

# Build Product Service
Build-Service "Product Service" ".\product-service"

# Build Log Receiver Service
Build-Service "Log Receiver Service" ".\log-receiver-service"

# Build Order Service
Write-Status "Building Order Service..."
Push-Location ".\order-service"

try {
    # For Python service, we just need to ensure requirements are available
    if (Test-Path "requirements.txt") {
        Write-Success "Order Service requirements.txt found!"
    } else {
        Write-Error "Order Service requirements.txt not found"
        exit 1
    }
}
catch {
    Write-Error "Failed to build Order Service : $_"
    exit 1
}
finally {
    Pop-Location
}

Write-Success "All services built successfully!"

# Run docker-compose
Write-Status "Starting all services with docker-compose..."
try {
    docker-compose up -d
    if ($LASTEXITCODE -eq 0) {
        Write-Success "All services started successfully!"
        Write-Status "Services are running on:"
        Write-Host "  - API Gateway: http://localhost:8000" -ForegroundColor White
        Write-Host "  - User Service: http://localhost:8081" -ForegroundColor White
        Write-Host "  - Product Service: http://localhost:8082" -ForegroundColor White
        Write-Host "  - Order Service: http://localhost:8084" -ForegroundColor White
        Write-Host "  - Log Receiver Service: http://localhost:8083" -ForegroundColor White
        Write-Host ""
        Write-Status "You can test the services with:"
        Write-Host "  - API Gateway test: curl http://localhost:8000/test" -ForegroundColor White
        Write-Host "  - User Service test: curl http://localhost:8081/test" -ForegroundColor White
        Write-Host "  - Product Service test: curl http://localhost:8082/test" -ForegroundColor White
        Write-Host "  - Order Service test: curl http://localhost:8084/test" -ForegroundColor White
        Write-Host ""
        Write-Status "To view logs: docker-compose logs -f"
        Write-Status "To stop services: docker-compose down"
    } else {
        Write-Error "Failed to start services with docker-compose"
        exit 1
    }
}
catch {
    Write-Error "Failed to start services with docker-compose : $_"
    exit 1
} 