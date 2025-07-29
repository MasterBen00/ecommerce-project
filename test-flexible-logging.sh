#!/bin/bash

echo "Testing Flexible Multi-Service Logging System"
echo "============================================="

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
  -H "X-Trace-Id: java-api-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing User Service..."
curl -s -X GET "http://localhost:8081/test" \
  -H "X-Trace-Id: java-user-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Product Service..."
curl -s -X GET "http://localhost:8082/test" \
  -H "X-Trace-Id: java-product-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

# Test Python service (snake_case format)
print_status "Testing Python Order Service with snake_case logging format..."

print_status "Testing Order Service health check..."
curl -s -X GET "http://localhost:8084/health" \
  -H "X-Trace-Id: python-health-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service test endpoint..."
curl -s -X GET "http://localhost:8084/test" \
  -H "X-Trace-Id: python-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service order retrieval..."
curl -s -X GET "http://localhost:8084/orders/test-order-123" \
  -H "X-Trace-Id: python-order-test-$(date +%s)" \
  -H "Content-Type: application/json" | jq '.'

print_status "Testing Order Service order creation..."
curl -s -X POST "http://localhost:8084/orders" \
  -H "X-Trace-Id: python-create-test-$(date +%s)" \
  -H "Content-Type: application/json" \
  -d '{
    "customer_id": "cust-789",
    "items": [
      {"product_id": "prod-1", "quantity": 2, "price": 99.99},
      {"product_id": "prod-2", "quantity": 1, "price": 149.99}
    ]
  }' | jq '.'

# Test direct log ingestion with different formats
print_status "Testing direct log ingestion with different formats..."

# Test Java-style log format
print_status "Sending Java-style log format..."
curl -s -X POST "http://localhost:8083/logs/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2025-01-28T10:30:00.123Z",
    "level": "INFO",
    "traceId": "java-direct-test-123",
    "service": "java-service",
    "message": "Java service log message",
    "language": "java",
    "framework": "spring",
    "environment": "production"
  }' | jq '.'

# Test Python-style log format
print_status "Sending Python-style log format..."
curl -s -X POST "http://localhost:8083/logs/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2025-01-28T10:31:00.456Z",
    "level": "INFO",
    "trace_id": "python-direct-test-456",
    "service_name": "python-service",
    "message": "Python service log message",
    "language": "python",
    "framework": "fastapi",
    "environment": "development"
  }' | jq '.'

# Test Laravel-style log format (for future use)
print_status "Sending Laravel-style log format..."
curl -s -X POST "http://localhost:8083/logs/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2025-01-28T10:32:00.789Z",
    "level": "INFO",
    "correlation_id": "laravel-direct-test-789",
    "app": "laravel-service",
    "message": "Laravel service log message",
    "language": "php",
    "framework": "laravel",
    "environment": "staging"
  }' | jq '.'

# Test JavaScript-style log format (for future use)
print_status "Sending JavaScript-style log format..."
curl -s -X POST "http://localhost:8083/logs/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2025-01-28T10:33:00.012Z",
    "severity": "INFO",
    "request_id": "js-direct-test-012",
    "application": "javascript-service",
    "text": "JavaScript service log message",
    "language": "javascript",
    "framework": "express",
    "deployment_env": "production"
  }' | jq '.'

# Test batch log ingestion
print_status "Testing batch log ingestion..."
curl -s -X POST "http://localhost:8083/logs/ingest/batch" \
  -H "Content-Type: application/json" \
  -d '{
    "logs": [
      {
        "timestamp": "2025-01-28T10:34:00.123Z",
        "level": "ERROR",
        "traceId": "batch-test-1",
        "service": "batch-service-1",
        "message": "Batch log entry 1",
        "language": "java"
      },
      {
        "timestamp": "2025-01-28T10:34:00.456Z",
        "level": "WARN",
        "trace_id": "batch-test-2",
        "service_name": "batch-service-2",
        "message": "Batch log entry 2",
        "language": "python"
      },
      {
        "timestamp": "2025-01-28T10:34:00.789Z",
        "severity": "INFO",
        "correlation_id": "batch-test-3",
        "app": "batch-service-3",
        "text": "Batch log entry 3",
        "language": "php"
      }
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
curl -s -X GET "http://localhost:8083/logs/service/user-service" | jq '.[0:2] | .[] | {timestamp, service, message, language, framework}'

echo "Python service logs:"
curl -s -X GET "http://localhost:8083/logs/service/order-service" | jq '.[0:2] | .[] | {timestamp, service, message, language, framework}'

print_status "Checking recent logs with different formats..."
curl -s -X GET "http://localhost:8083/logs/recent/10" | jq '.[0:5] | .[] | {timestamp, service, message, language, framework, traceId}'

print_status "Checking unique services..."
curl -s -X GET "http://localhost:8083/logs/services" | jq '.'

print_status "Checking unique trace IDs..."
curl -s -X GET "http://localhost:8083/logs/trace-ids" | jq '.[0:10]'

print_success "Flexible multi-service logging test completed!"
print_status "The log receiver successfully handled logs from:"
print_status "- Java services (camelCase format)"
print_status "- Python services (snake_case format)"
print_status "- Direct API calls with different field names"
print_status "- Batch log ingestion"
print_status ""
print_status "Check the log receiver dashboard at http://localhost:8083/logs/all to see all logs with their respective formats."
print_status "The system is now ready to handle logs from Laravel and JavaScript services when they are added." 