# Flexible Multi-Service Logging System

This system provides a unified logging infrastructure that can handle logs from multiple services written in different programming languages and frameworks, each with their own logging conventions.

## Overview

The logging system consists of:
- **Log Receiver Service**: A Spring Boot application that receives and stores logs from all services
- **Logstash**: Processes and forwards logs from file-based services
- **Multiple Services**: Java (Spring), Python (FastAPI), and future Laravel/JavaScript services

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Java Services │    │  Python Service │    │ Future Services │
│  (Spring Boot)  │    │   (FastAPI)     │    │ (Laravel/JS)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Log Files     │    │   Log Files     │    │   Log Files     │
│  (JSON format)  │    │  (JSON format)  │    │  (JSON format)  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                        Logstash                                 │
│              (Processes and forwards logs)                      │
└─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Log Receiver Service                         │
│              (Stores and provides API access)                  │
└─────────────────────────────────────────────────────────────────┘
```

## Supported Log Formats

The system is designed to handle various log formats flexibly:

### Java Services (camelCase)
```json
{
  "timestamp": "2025-01-28T10:30:00.123Z",
  "level": "INFO",
  "traceId": "java-test-123",
  "service": "user-service",
  "message": "User authentication successful",
  "userId": "user-123",
  "userRole": "USER"
}
```

### Python Services (snake_case)
```json
{
  "timestamp": "2025-01-28T10:31:00.456Z",
  "level": "INFO",
  "trace_id": "python-test-456",
  "service_name": "order-service",
  "message": "order_processing_initiated",
  "order_id": "order-789",
  "customer_id": "cust-456"
}
```

### Laravel Services (future)
```json
{
  "timestamp": "2025-01-28T10:32:00.789Z",
  "level": "INFO",
  "correlation_id": "laravel-test-789",
  "app": "laravel-service",
  "message": "Laravel service log message"
}
```

### JavaScript Services (future)
```json
{
  "timestamp": "2025-01-28T10:33:00.012Z",
  "severity": "INFO",
  "request_id": "js-test-012",
  "application": "javascript-service",
  "text": "JavaScript service log message"
}
```

## Log Receiver Service

### Core Features

1. **Flexible Field Mapping**: Automatically maps different field names to standard fields
2. **Multiple Input Formats**: Handles various timestamp formats and field naming conventions
3. **Batch Processing**: Supports bulk log ingestion for better performance
4. **Raw Data Storage**: Stores original log data for debugging and analysis

### API Endpoints

#### Single Log Ingestion
```bash
POST /logs/ingest
Content-Type: application/json

{
  "timestamp": "2025-01-28T10:30:00.123Z",
  "level": "INFO",
  "traceId": "test-123",
  "service": "my-service",
  "message": "Log message"
}
```

#### Batch Log Ingestion
```bash
POST /logs/ingest/batch
Content-Type: application/json

{
  "logs": [
    {
      "timestamp": "2025-01-28T10:30:00.123Z",
      "level": "INFO",
      "traceId": "batch-1",
      "service": "service-1",
      "message": "Log 1"
    },
    {
      "timestamp": "2025-01-28T10:31:00.456Z",
      "level": "ERROR",
      "trace_id": "batch-2",
      "service_name": "service-2",
      "message": "Log 2"
    }
  ]
}
```

#### Query Endpoints
- `GET /logs/all` - Get all logs
- `GET /logs/service/{serviceName}` - Get logs by service
- `GET /logs/trace/{traceId}` - Get logs by trace ID
- `GET /logs/level/{level}` - Get logs by level
- `GET /logs/recent/{minutes}` - Get recent logs
- `GET /logs/search?q={query}` - Search logs by message
- `GET /logs/statistics` - Get log statistics

### Field Mapping

The system automatically maps various field names to standard fields:

| Standard Field | Possible Source Fields |
|----------------|------------------------|
| `timestamp` | `timestamp`, `time`, `created_at`, `createdAt`, `date`, `datetime` |
| `level` | `level`, `log_level`, `severity`, `priority` |
| `traceId` | `traceId`, `trace_id`, `traceid`, `correlation_id`, `request_id` |
| `service` | `service`, `service_name`, `serviceName`, `app`, `application` |
| `message` | `message`, `msg`, `log_message`, `text`, `content` |

## Logstash Configuration

### Main Configuration (`logstash.conf`)
Processes logs from Java services and forwards them to the log receiver.

### Order Service Configuration (`order-service/logstash-batch.conf`)
Processes logs from the Python order service with specific field mappings.

## Testing

Use the provided test script to verify the system:

```bash
chmod +x test-flexible-logging.sh
./test-flexible-logging.sh
```

This script tests:
- Java services (camelCase format)
- Python services (snake_case format)
- Direct API calls with different field names
- Batch log ingestion
- Various query endpoints

## Adding New Services

To add a new service (e.g., Laravel or JavaScript):

1. **Configure Logging**: Set up structured JSON logging in your service
2. **Add Logstash Input**: Add a new file input in `logstash.conf`
3. **Configure Field Mapping**: Add service-specific field mappings in Logstash
4. **Test**: Use the test script to verify log ingestion

### Example: Adding Laravel Service

1. **Laravel Logging Configuration**:
```php
// config/logging.php
'channels' => [
    'json' => [
        'driver' => 'single',
        'path' => storage_path('logs/laravel-service.log'),
        'level' => env('LOG_LEVEL', 'debug'),
        'tap' => [App\Logging\JsonFormatter::class],
    ],
],
```

2. **Logstash Configuration**:
```ruby
# Add to logstash.conf
file {
  path => "logs/laravel-service.log"
  type => "laravel-service"
  start_position => "beginning"
  codec => json
}

# Add to filter section
if [type] == "laravel-service" {
  mutate {
    add_field => { "service" => "laravel-service" }
    add_field => { "language" => "php" }
    add_field => { "framework" => "laravel" }
  }
}
```

## Database Schema

The `log_entries` table stores:
- **Required Fields**: `timestamp`, `traceId`, `message`
- **Optional Fields**: `level`, `service`, `language`, `framework`, `environment`, `loggerName`
- **Debug Fields**: `rawData` (stores original log data)

## Best Practices

1. **Consistent Trace IDs**: Use the same trace ID across all services in a request
2. **Structured Logging**: Use JSON format for all logs
3. **Meaningful Messages**: Include relevant context in log messages
4. **Appropriate Log Levels**: Use correct log levels (DEBUG, INFO, WARN, ERROR)
5. **Field Naming**: Follow your language/framework conventions

## Monitoring and Debugging

- **Log Receiver Dashboard**: `http://localhost:8083/logs/all`
- **Statistics**: `http://localhost:8083/logs/statistics`
- **Service-specific Logs**: `http://localhost:8083/logs/service/{serviceName}`
- **Trace-based Logs**: `http://localhost:8083/logs/trace/{traceId}`

## Future Enhancements

- **Real-time Log Streaming**: WebSocket support for live log viewing
- **Log Analytics**: Advanced querying and aggregation
- **Alerting**: Configurable alerts based on log patterns
- **Log Retention**: Automatic log cleanup and archiving
- **Service Discovery**: Automatic service detection and configuration 