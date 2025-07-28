# Network Configuration for Real-World Deployment

This document provides examples of how to configure the services for deployment across different servers in a real-world scenario.

## Server Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │    │   User Service  │    │ Product Service │
│   Server        │    │   Server        │    │   Server        │
│                 │    │                 │    │                 │
│ Port: 8000      │    │ Port: 8081      │    │ Port: 8082      │
│ IP: 10.0.1.10   │    │ IP: 10.0.1.11   │    │ IP: 10.0.1.12   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │ Log Receiver    │
                    │ Server          │
                    │                 │
                    │ Port: 8083      │
                    │ IP: 10.0.1.13   │
                    └─────────────────┘
```

## Configuration Examples

### 1. API Gateway Server Configuration

**application.properties:**
```properties
spring.application.name=api-gateway
server.port=8000

# Service URLs for different servers
app.user-service.url=http://10.0.1.11:8081
app.product-service.url=http://10.0.1.12:8082
```

**logstash-api-gateway.conf:**
```conf
input {
  file {
    path => "logs/api-gateway.log"
    type => "api-gateway"
    start_position => "beginning"
    codec => json
  }
}

output {
  http {
    url => "http://10.0.1.13:8083/logs/ingest"
    http_method => "POST"
    format => "json"
    mapping => {
      "timestamp" => "%{@timestamp}"
      "level" => "%{level}"
      "traceId" => "%{traceId}"
      "service" => "%{service}"
      "message" => "%{message}"
    }
    headers => {
      "Content-Type" => "application/json"
    }
  }
}
```

### 2. User Service Server Configuration

**application.properties:**
```properties
spring.application.name=user-service
server.port=8081

# Database configuration
spring.datasource.url=jdbc:mysql://10.0.1.20:3306/userdb
spring.datasource.username=myuser
spring.datasource.password=secret
```

**logstash-user-service.conf:**
```conf
input {
  file {
    path => "logs/user-service.log"
    type => "user-service"
    start_position => "beginning"
    codec => json
  }
}

output {
  http {
    url => "http://10.0.1.13:8083/logs/ingest"
    http_method => "POST"
    format => "json"
    mapping => {
      "timestamp" => "%{@timestamp}"
      "level" => "%{level}"
      "traceId" => "%{traceId}"
      "service" => "%{service}"
      "message" => "%{message}"
    }
    headers => {
      "Content-Type" => "application/json"
    }
  }
}
```

### 3. Product Service Server Configuration

**application.properties:**
```properties
spring.application.name=product-service
server.port=8082

# Database configuration
spring.datasource.url=jdbc:mysql://10.0.1.21:3306/productdb
spring.datasource.username=myuser
spring.datasource.password=secret
```

**logstash-product-service.conf:**
```conf
input {
  file {
    path => "logs/product-service.log"
    type => "product-service"
    start_position => "beginning"
    codec => json
  }
}

output {
  http {
    url => "http://10.0.1.13:8083/logs/ingest"
    http_method => "POST"
    format => "json"
    mapping => {
      "timestamp" => "%{@timestamp}"
      "level" => "%{level}"
      "traceId" => "%{traceId}"
      "service" => "%{service}"
      "message" => "%{message}"
    }
    headers => {
      "Content-Type" => "application/json"
    }
  }
}
```

### 4. Log Receiver Server Configuration

**application.properties:**
```properties
spring.application.name=log-receiver-service
server.port=8083

# Database for log storage (optional)
spring.datasource.url=jdbc:postgresql://10.0.1.22:5432/logdb
spring.datasource.username=loguser
spring.datasource.password=logpass
```

## Deployment Commands

### API Gateway Server
```bash
# On API Gateway server (10.0.1.10)
./deploy-api-gateway-server.sh
```

### User Service Server
```bash
# On User Service server (10.0.1.11)
./deploy-user-service-server.sh
```

### Product Service Server
```bash
# On Product Service server (10.0.1.12)
./deploy-product-service-server.sh
```

### Log Receiver Server
```bash
# On Log Receiver server (10.0.1.13)
./deploy-log-receiver-server.sh
```

## Network Security Considerations

1. **Firewall Rules:**
   - Allow traffic between services on required ports
   - Restrict access to log receiver from only service servers
   - Use VPN or private network for inter-service communication

2. **SSL/TLS:**
   - Use HTTPS for all service communications
   - Configure SSL certificates for each service
   - Use mutual TLS for service-to-service authentication

3. **Load Balancing:**
   - Use load balancers for high availability
   - Configure health checks for each service
   - Implement circuit breakers for fault tolerance

## Monitoring and Alerting

1. **Service Health Checks:**
   ```bash
   # Check API Gateway
   curl http://10.0.1.10:8000/actuator/health
   
   # Check User Service
   curl http://10.0.1.11:8081/actuator/health
   
   # Check Product Service
   curl http://10.0.1.12:8082/actuator/health
   
   # Check Log Receiver
   curl http://10.0.1.13:8083/actuator/health
   ```

2. **Log Monitoring:**
   ```bash
   # Check logs by service
   curl http://10.0.1.13:8083/logs/service/api-gateway
   curl http://10.0.1.13:8083/logs/service/user-service
   curl http://10.0.1.13:8083/logs/service/product-service
   ```

## Troubleshooting

1. **Network Connectivity:**
   ```bash
   # Test connectivity between servers
   telnet 10.0.1.11 8081  # From API Gateway to User Service
   telnet 10.0.1.12 8082  # From API Gateway to Product Service
   telnet 10.0.1.13 8083  # From all services to Log Receiver
   ```

2. **Log Forwarding Issues:**
   - Check Logstash container logs
   - Verify network connectivity to log receiver
   - Ensure log files are being written and readable

3. **Trace ID Propagation:**
   - Check MDC configuration in each service
   - Verify RestTemplate interceptor is working
   - Test with explicit trace ID in headers 