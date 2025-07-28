#!/bin/bash

# Log Receiver Server Deployment Script
# This script deploys the Log Receiver Service with MySQL

echo "Deploying Log Receiver Server..."

# 1. Start MySQL database
echo "Starting MySQL database..."
cd log-receiver-service
docker-compose up -d mysql
cd ..

# 2. Wait for MySQL to be ready
echo "Waiting for MySQL to be ready..."
sleep 10

# 3. Build the Log Receiver Service
echo "Building Log Receiver Service..."
cd log-receiver-service
./gradlew build -x test
cd ..

# 4. Start the Log Receiver Service
echo "Starting Log Receiver Service..."
java -jar log-receiver-service/build/libs/*.jar &
LOG_RECEIVER_PID=$!

echo "Log Receiver Server deployed successfully!"
echo "Log Receiver PID: $LOG_RECEIVER_PID"
echo "MySQL database: localhost:3308"
echo ""
echo "To stop the service:"
echo "kill $LOG_RECEIVER_PID"
echo "cd log-receiver-service && docker-compose down"
echo ""
echo "Log Receiver endpoints:"
echo "- POST http://localhost:8083/logs/ingest"
echo "- GET  http://localhost:8083/logs/trace/{traceId}"
echo "- GET  http://localhost:8083/logs/all"
echo "- GET  http://localhost:8083/logs/service/{serviceName}"
echo "- GET  http://localhost:8083/logs/level/{level}"
echo "- GET  http://localhost:8083/logs/recent/{minutes}"
echo "- GET  http://localhost:8083/logs/search?q={searchText}"
echo "- GET  http://localhost:8083/logs/statistics"
echo "- GET  http://localhost:8083/logs/trace-ids"
echo "- GET  http://localhost:8083/logs/services"
echo "- GET  http://localhost:8083/logs/count"
echo "- DELETE http://localhost:8083/logs/clear" 