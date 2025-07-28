# Microservice Logging Architecture with Trace ID Propagation

This project implements a microservice architecture with structured logging and trace ID propagation across services.

## Architecture Overview

- **API Gateway** (Port 8000): Entry point that generates/propagates trace IDs
- **User Service** (Port 8081): Authentication and user management
- **Product Service** (Port 8082): Product management
- **Log Receiver Service** (Port 8083): Centralized log collection and storage
- **Logstash**: Log forwarding agent that reads service logs and sends them to the log receiver

## Features

### 1. Trace ID Propagation
- Each request gets a unique trace ID (UUID)
- If no `X-Trace-Id` header exists, a new one is generated
- Trace ID is propagated to all downstream services
- All log entries include the trace ID for correlation

### 2. Structured JSON Logging
- All services use Logback with JSON encoder
- Log format includes: timestamp, level, traceId, service, message
- Logs are written to both console and files

### 3. Centralized Log Collection
- Logstash reads log files from all services
- Forwards logs to the log receiver service via HTTP
- Log receiver stores logs in memory with query capabilities

## Quick Start

### Prerequisites
- Java 24
- Docker and Docker Compose
- Gradle

### Option 1: Run with Docker Compose (All-in-One)

1. **Build and start all services:**
   ```bash
   docker-compose up --build
   ```

2. **Test the system:**
   ```bash
   curl http://localhost:8000/test
   ```

3. **View logs by trace ID:**
   ```bash
   # Get the trace ID from the response above, then:
   curl http://localhost:8083/logs/trace/{traceId}
   ```

### Option 2: Real-World Deployment (Separate Servers)

This approach simulates real-world deployment where each service runs on a separate server.

1. **Deploy Log Receiver Server first:**
   ```bash
   chmod +x deploy-log-receiver-server.sh
   ./deploy-log-receiver-server.sh
   ```

2. **Deploy User Service Server:**
   ```bash
   chmod +x deploy-user-service-server.sh
   ./deploy-user-service-server.sh
   ```

3. **Deploy Product Service Server:**
   ```bash
   chmod +x deploy-product-service-server.sh
   ./deploy-product-service-server.sh
   ```

4. **Deploy API Gateway Server:**
   ```bash
   chmod +x deploy-api-gateway-server.sh
   ./deploy-api-gateway-server.sh
   ```

5. **Test the system:**
   ```bash
   curl http://localhost:8000/test
   ```

### Option 3: Manual Deployment

1. **Create logs directory:**
   ```bash
   mkdir logs
   ```

2. **Build all services:**
   ```bash
   ./api-gateway/gradlew build
   ./user-service/gradlew build
   ./product-service/gradlew build
   ./log-receiver-service/gradlew build
   ```

3. **Start services in order:**
   ```bash
   # Terminal 1 - Log Receiver Service
   java -jar log-receiver-service/build/libs/*.jar
   
   # Terminal 2 - User Service
   java -jar user-service/build/libs/*.jar
   
   # Terminal 3 - Product Service
   java -jar product-service/build/libs/*.jar
   
   # Terminal 4 - API Gateway
   java -jar api-gateway/build/libs/*.jar
   ```

4. **Start Logstash instances for each service:**
   ```bash
   # Logstash for API Gateway
   docker run -d --name logstash-api-gateway \
     -v $(pwd)/logs:/logs \
     -v $(pwd)/logstash-api-gateway.conf:/usr/share/logstash/pipeline/logstash.conf \
     docker.elastic.co/logstash/logstash:8.11.0
   
   # Logstash for User Service
   docker run -d --name logstash-user-service \
     -v $(pwd)/logs:/logs \
     -v $(pwd)/logstash-user-service.conf:/usr/share/logstash/pipeline/logstash.conf \
     docker.elastic.co/logstash/logstash:8.11.0
   
   # Logstash for Product Service
   docker run -d --name logstash-product-service \
     -v $(pwd)/logs:/logs \
     -v $(pwd)/logstash-product-service.conf:/usr/share/logstash/pipeline/logstash.conf \
     docker.elastic.co/logstash/logstash:8.11.0
   ```

## API Endpoints

### Test Endpoints
- `GET /test` - Available on all services (api-gateway, user-service, product-service)

### Log Receiver Service Endpoints
- `POST /logs/ingest` - Receive log entries
- `GET /logs/trace/{traceId}` - Get logs by trace ID
- `GET /logs/all` - Get all logs
- `GET /logs/service/{serviceName}` - Get logs by service
- `DELETE /logs/clear` - Clear all logs

## Log Format

Each log entry follows this JSON structure:
```json
{
  "timestamp": "2025-07-28T14:12:55Z",
  "level": "INFO",
  "traceId": "8d4f1234-5678-9abc-def0-123456789abc",
  "service": "user-service",
  "message": "User fetched: ID=3"
}
```

## Configuration

### Logstash Configuration
Each service has its own Logstash configuration:
- `logstash-api-gateway.conf`: For API Gateway server
- `logstash-user-service.conf`: For User Service server  
- `logstash-product-service.conf`: For Product Service server

Each config includes:
- Input: File reading from service log files
- Filter: Field mapping and validation
- Output: HTTP forwarding to log receiver service

### Service Configuration
Each service has:
- `logback-spring.xml`: JSON logging configuration
- `application.properties`: Service-specific settings
- `TraceIdFilter`: Trace ID propagation logic
- `RestTemplateConfig` (API Gateway): Automatic trace ID propagation in HTTP calls

## Testing the System

1. **Make a request through the API gateway:**
   ```bash
   curl http://localhost:8000/test
   ```

2. **Check the response includes trace ID and service responses**

3. **Query logs by trace ID:**
   ```bash
   # Replace {traceId} with the actual trace ID from the response
   curl http://localhost:8083/logs/trace/{traceId}
   ```

4. **View all logs:**
   ```bash
   curl http://localhost:8083/logs/all
   ```

## Troubleshooting

### Common Issues

1. **Services can't connect to each other:**
   - Ensure all services are running
   - Check port configurations
   - Verify Docker network connectivity

2. **Logs not appearing in log receiver:**
   - Check Logstash is running
   - Verify log file paths in logstash.conf
   - Check log receiver service is accessible

3. **Trace ID not propagating:**
   - Verify TraceIdFilter is properly configured
   - Check HTTP headers in service calls
   - Ensure MDC is properly set up

### Log Locations
- API Gateway: `logs/api-gateway.log`
- User Service: `logs/user-service.log`
- Product Service: `logs/product-service.log`

## Development

### Adding a New Service
1. Create the service with Spring Boot
2. Add `TraceIdFilter` for trace ID propagation
3. Configure `logback-spring.xml` for JSON logging
4. Add service to `logstash.conf`
5. Update `docker-compose.yml` if using Docker

### Extending Log Receiver
- Add database persistence (e.g., PostgreSQL, Elasticsearch)
- Implement log retention policies
- Add authentication and authorization
- Create a web UI for log visualization

## Production Considerations

- Use a proper database for log storage
- Implement log rotation and retention policies
- Add authentication to log receiver endpoints
- Use a message queue (e.g., Kafka) for log buffering
- Implement log aggregation with ELK stack or similar
- Add monitoring and alerting for log processing 