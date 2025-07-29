#!/bin/bash

echo "🚀 Starting automated build and run process..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to build a service
build_service() {
    local service_name=$1
    local service_path=$2
    
    print_status "Building $service_name..."
    cd "$service_path"
    
    if ./gradlew build -x test; then
        print_success "$service_name built successfully!"
    else
        print_error "Failed to build $service_name"
        exit 1
    fi
    
    cd - > /dev/null
}

# Stop any running containers first
print_status "Stopping any existing containers..."
docker-compose down

# Clean up any existing images to force rebuild
print_status "Removing existing images to force rebuild..."
docker-compose down --rmi all

# Build all services
print_status "Building all services..."

# Build API Gateway
build_service "API Gateway" "./api-gateway"

# Build User Service
build_service "User Service" "./user-service"

# Build Product Service
build_service "Product Service" "./product-service"

# Build Log Receiver Service
build_service "Log Receiver Service" "./log-receiver-service"

# Build Order Service
print_status "Building Order Service..."
cd "./order-service"

if [ -f "requirements.txt" ]; then
    print_success "Order Service requirements.txt found!"
else
    print_error "Order Service requirements.txt not found"
    exit 1
fi

cd - > /dev/null

print_success "All services built successfully!"

# Run docker-compose
print_status "Starting all services with docker-compose..."
if docker-compose up -d; then
    print_success "All services started successfully!"
    print_status "Services are running on:"
    echo "  - API Gateway: http://localhost:8000"
    echo "  - User Service: http://localhost:8081"
    echo "  - Product Service: http://localhost:8082"
    echo "  - Order Service: http://localhost:8084"
    echo "  - Log Receiver Service: http://localhost:8083"
    echo ""
    print_status "You can test the services with:"
    echo "  - API Gateway test: curl http://localhost:8000/test"
    echo "  - User Service test: curl http://localhost:8081/test"
    echo "  - Product Service test: curl http://localhost:8082/test"
    echo "  - Order Service test: curl http://localhost:8084/test"
    echo ""
    print_status "To view logs: docker-compose logs -f"
    print_status "To stop services: docker-compose down"
else
    print_error "Failed to start services with docker-compose"
    exit 1
fi 