#!/bin/bash

echo "Starting Logstash with Real-time Log Forwarding..."
echo "=================================================="

# Stop any existing Logstash containers
echo "Stopping existing Logstash containers..."
docker stop logstash-api-gateway logstash-user-service logstash-product-service 2>/dev/null
docker rm logstash-api-gateway logstash-user-service logstash-product-service 2>/dev/null

# Create logs directory if it doesn't exist
mkdir -p logs

# Start Logstash for API Gateway
echo "Starting Logstash for API Gateway..."
docker run -d \
  --name logstash-api-gateway \
  -v $(pwd)/logs:/logs \
  -v $(pwd)/logstash-api-gateway.conf:/usr/share/logstash/pipeline/logstash.conf \
  -e LS_JAVA_OPTS="-Xmx256m -Xms256m" \
  docker.elastic.co/logstash/logstash:8.11.0

# Start Logstash for User Service
echo "Starting Logstash for User Service..."
docker run -d \
  --name logstash-user-service \
  -v $(pwd)/logs:/logs \
  -v $(pwd)/logstash-user-service.conf:/usr/share/logstash/pipeline/logstash.conf \
  -e LS_JAVA_OPTS="-Xmx256m -Xms256m" \
  docker.elastic.co/logstash/logstash:8.11.0

# Start Logstash for Product Service
echo "Starting Logstash for Product Service..."
docker run -d \
  --name logstash-product-service \
  -v $(pwd)/logs:/logs \
  -v $(pwd)/logstash-product-service.conf:/usr/share/logstash/pipeline/logstash.conf \
  -e LS_JAVA_OPTS="-Xmx256m -Xms256m" \
  docker.elastic.co/logstash/logstash:8.11.0

echo ""
echo "Logstash containers started successfully!"
echo ""
echo "Container status:"
docker ps --filter "name=logstash" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
echo ""
echo "To view Logstash logs:"
echo "docker logs -f logstash-api-gateway"
echo "docker logs -f logstash-user-service"
echo "docker logs -f logstash-product-service"
echo ""
echo "To stop Logstash:"
echo "docker stop logstash-api-gateway logstash-user-service logstash-product-service" 