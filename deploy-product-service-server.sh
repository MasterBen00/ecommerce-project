#!/bin/bash

# Product Service Server Deployment Script
# This script deploys the Product Service and its Logstash agent

echo "Deploying Product Service Server..."

# 1. Build the Product Service
echo "Building Product Service..."
cd product-service
./gradlew build -x test
cd ..

# 2. Create logs directory
mkdir -p logs

# 3. Start the Product Service
echo "Starting Product Service..."
java -jar product-service/build/libs/*.jar &
PRODUCT_SERVICE_PID=$!

# 4. Start log forwarder
echo "Starting log forwarder..."
cd product-service
chmod +x log-forwarder.sh
./log-forwarder.sh &
LOG_FORWARDER_PID=$!
cd ..

echo "Product Service Server deployed successfully!"
echo "Product Service PID: $PRODUCT_SERVICE_PID"
echo "Log Forwarder PID: $LOG_FORWARDER_PID"
echo ""
echo "To stop the services:"
echo "kill $PRODUCT_SERVICE_PID"
echo "kill $LOG_FORWARDER_PID"
echo "cd product-service && docker-compose down" 