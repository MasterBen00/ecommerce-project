#!/bin/bash

echo "Testing Multi-Format Logging System"
echo "==================================="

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

# Test Java services (camelCase format)
print_status "Testing Java services with camelCase logging format..."

print_status "Testing API Gateway..."
curl -s -X GET "http://localhost:8080/test" \
  -H "X-Trace-Id: java-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing User Service..."
curl -s -X GET "http://localhost:8081/test" \
  -H "X-Trace-Id: java-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Product Service..."
curl -s -X GET "http://localhost:8082/test" \
  -H "X-Trace-Id: java-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

# Test Python service (snake_case format)
print_status "Testing Python Order Service with snake_case logging format..."

print_status "Testing Order Service health check..."
curl -s -X GET "http://localhost:8084/health" \
  -H "X-Trace-Id: python-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service test endpoint..."
curl -s -X GET "http://localhost:8084/test" \
  -H "X-Trace-Id: python-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service order retrieval..."
curl -s -X GET "http://localhost:8084/orders/test-order-123" \
  -H "X-Trace-Id: python-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service order creation..."
curl -s -X POST "http://localhost:8084/orders" \
  -H "X-Trace-Id: python-test-$(date +%s)" \
  -H "Content-Type: application/json" \
  -d '{
    "customer_id": "cust-789",
    "items": [
      {"product_id": "prod-1", "quantity": 2, "price": 99.99},
      {"product_id": "prod-2", "quantity": 1, "price": 149.99}
    ]
  }' | jq '.'

# Wait for logs to be processed
print_status "Waiting for logs to be processed..."
sleep 5

# Check log receiver statistics
print_status "Checking log receiver statistics..."
curl -s -X GET "http://localhost:8083/logs/statistics" | jq '.'

print_status "Checking logs by service..."
echo "Java services logs:"
curl -s -X GET "http://localhost:8083/logs/service/user-service" | jq '.[0:3] | .[] | {service, message, language, framework, logFormat}'

echo "Python service logs:"
curl -s -X GET "http://localhost:8083/logs/service/order-service" | jq '.[0:3] | .[] | {service, message, language, framework, logFormat}'

print_status "Checking recent logs..."
curl -s -X GET "http://localhost:8083/logs/recent/10" | jq '.[0:5] | .[] | {timestamp, service, message, language, framework, logFormat}'

print_success "Multi-format logging test completed!"
print_status "Check the log receiver dashboard at http://localhost:8083/logs/all to see both Java and Python logs with their respective formats." 