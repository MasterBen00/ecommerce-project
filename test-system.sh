#!/bin/bash

echo "Testing Microservice Logging Architecture"
echo "=========================================="

# Wait for services to be ready
echo "Waiting for services to be ready..."
sleep 10

# Test API Gateway
echo "1. Testing API Gateway..."
RESPONSE=$(curl -s http://localhost:8000/test)
echo "Response: $RESPONSE"

# Extract trace ID from response
TRACE_ID=$(echo $RESPONSE | grep -o '"traceId":"[^"]*"' | cut -d'"' -f4)
echo "Trace ID: $TRACE_ID"

if [ -n "$TRACE_ID" ]; then
    echo "2. Querying logs by trace ID..."
    LOGS=$(curl -s http://localhost:8083/logs/trace/$TRACE_ID)
    echo "Logs for trace ID $TRACE_ID:"
    echo "$LOGS" | jq '.' 2>/dev/null || echo "$LOGS"
else
    echo "No trace ID found in response"
fi

echo ""
echo "3. All logs in the system:"
ALL_LOGS=$(curl -s http://localhost:8083/logs/all)
echo "$ALL_LOGS" | jq '.' 2>/dev/null || echo "$ALL_LOGS"

echo ""
echo "4. Logs by service:"
echo "API Gateway logs:"
curl -s http://localhost:8083/logs/service/api-gateway | jq '.' 2>/dev/null || curl -s http://localhost:8083/logs/service/api-gateway

echo ""
echo "User Service logs:"
curl -s http://localhost:8083/logs/service/user-service | jq '.' 2>/dev/null || curl -s http://localhost:8083/logs/service/user-service

echo ""
echo "Product Service logs:"
curl -s http://localhost:8083/logs/service/product-service | jq '.' 2>/dev/null || curl -s http://localhost:8083/logs/service/product-service

echo ""
echo "Test completed!" 