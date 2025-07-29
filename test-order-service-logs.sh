#!/bin/bash

echo "Testing Order Service Log Format"
echo "================================"

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

# Test order service endpoints
print_status "Testing Order Service endpoints..."

print_status "1. Health check..."
curl -s -X GET "http://localhost:8084/health" \
  -H "X-Trace-Id: test-trace-123" \
  -H "Content-Type: application/json"

echo ""
print_status "2. Test endpoint..."
curl -s -X GET "http://localhost:8084/test" \
  -H "X-Trace-Id: test-trace-456" \
  -H "Content-Type: application/json"

echo ""
print_status "3. Order retrieval..."
curl -s -X GET "http://localhost:8084/orders/test-order-123" \
  -H "X-Trace-Id: test-trace-789" \
  -H "Content-Type: application/json"

echo ""
print_status "4. Order creation..."
curl -s -X POST "http://localhost:8084/orders" \
  -H "X-Trace-Id: test-trace-012" \
  -H "Content-Type: application/json" \
  -d '{
    "customer_id": "cust-999",
    "items": [
      {"product_id": "prod-1", "quantity": 1, "price": 99.99}
    ]
  }'

echo ""
print_status "Waiting 3 seconds for logs to be written..."
sleep 3

print_status "5. Checking log file content..."
if [ -f "order-service/logs/order-service.log" ]; then
    echo "Last 5 lines of order-service.log:"
    tail -5 order-service/logs/order-service.log
else
    echo "Log file not found at order-service/logs/order-service.log"
fi

print_success "Order service log format test completed!" 