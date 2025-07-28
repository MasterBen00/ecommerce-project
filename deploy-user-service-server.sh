#!/bin/bash

# User Service Server Deployment Script
# This script deploys the User Service and its Logstash agent

echo "Deploying User Service Server..."

# 1. Build the User Service
echo "Building User Service..."
cd user-service
./gradlew build -x test
cd ..

# 2. Create logs directory
mkdir -p logs

# 3. Start the User Service
echo "Starting User Service..."
java -jar user-service/build/libs/*.jar &
USER_SERVICE_PID=$!

# 4. Start log forwarder
echo "Starting log forwarder..."
cd user-service
chmod +x log-forwarder.sh
./log-forwarder.sh &
LOG_FORWARDER_PID=$!
cd ..

echo "User Service Server deployed successfully!"
echo "User Service PID: $USER_SERVICE_PID"
echo "Log Forwarder PID: $LOG_FORWARDER_PID"
echo ""
echo "To stop the services:"
echo "kill $USER_SERVICE_PID"
echo "kill $LOG_FORWARDER_PID"
echo "cd user-service && docker-compose down" 