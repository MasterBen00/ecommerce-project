#!/bin/bash

echo "Testing Real-time Log Forwarding..."
echo "=================================="

# Wait for services to be ready
echo "Waiting for services to be ready..."
sleep 5

# Clear existing logs
echo "Clearing existing logs..."
curl -X DELETE http://localhost:8083/logs/clear

echo ""
echo "Starting real-time log monitoring..."
echo "Press Ctrl+C to stop monitoring"
echo ""

# Start monitoring logs in background
(
    while true; do
        echo "=== $(date) ==="
        echo "Total logs received: $(curl -s http://localhost:8083/logs/all | jq '. | length' 2>/dev/null || echo '0')"
        echo "API Gateway logs: $(curl -s http://localhost:8083/logs/service/api-gateway | jq '. | length' 2>/dev/null || echo '0')"
        echo "User Service logs: $(curl -s http://localhost:8083/logs/service/user-service | jq '. | length' 2>/dev/null || echo '0')"
        echo "Product Service logs: $(curl -s http://localhost:8083/logs/service/product-service | jq '. | length' 2>/dev/null || echo '0')"
        echo ""
        sleep 2
    done
) &
MONITOR_PID=$!

# Wait a moment for monitoring to start
sleep 3

# Make API calls to generate logs
echo "Making API calls to generate logs..."
echo ""

for i in {1..3}; do
    echo "Test $i: Making API call..."
    curl -s http://localhost:8000/test > /dev/null
    echo "API call $i completed"
    sleep 2
done

echo ""
echo "Waiting for logs to be forwarded..."
sleep 5

# Stop monitoring
kill $MONITOR_PID 2>/dev/null

echo ""
echo "Final log counts:"
echo "================="
echo "Total logs: $(curl -s http://localhost:8083/logs/all | jq '. | length' 2>/dev/null || echo '0')"
echo "API Gateway: $(curl -s http://localhost:8083/logs/service/api-gateway | jq '. | length' 2>/dev/null || echo '0')"
echo "User Service: $(curl -s http://localhost:8083/logs/service/user-service | jq '. | length' 2>/dev/null || echo '0')"
echo "Product Service: $(curl -s http://localhost:8083/logs/service/product-service | jq '. | length' 2>/dev/null || echo '0')"

echo ""
echo "Recent logs:"
echo "============"
curl -s http://localhost:8083/logs/all | jq '.[-5:]' 2>/dev/null || curl -s http://localhost:8083/logs/all

echo ""
echo "Test completed!" 