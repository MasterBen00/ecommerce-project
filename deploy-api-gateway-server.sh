#!/bin/bash

# API Gateway Server Deployment Script
# This script deploys the API Gateway service and its Logstash agent

echo "Deploying API Gateway Server..."

# 1. Build the API Gateway service
echo "Building API Gateway service..."
cd api-gateway
./gradlew build -x test
cd ..

# 2. Create logs directory
mkdir -p logs

# 3. Start the API Gateway service
echo "Starting API Gateway service..."
java -jar api-gateway/build/libs/*.jar &
API_GATEWAY_PID=$!

# 4. Start log forwarder
echo "Starting log forwarder..."
cd api-gateway
chmod +x log-forwarder.sh
./log-forwarder.sh &
LOG_FORWARDER_PID=$!
cd ..

echo "API Gateway Server deployed successfully!"
echo "API Gateway PID: $API_GATEWAY_PID"
echo "Log Forwarder PID: $LOG_FORWARDER_PID"
echo ""
echo "To stop the services:"
echo "kill $API_GATEWAY_PID"
echo "kill $LOG_FORWARDER_PID" 