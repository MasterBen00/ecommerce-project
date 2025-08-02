# Cart Microservice

A Node.js microservice for managing shopping cart functionality with Logstash integration for centralized logging.

## Features

-   RESTful API for cart management
-   Add/remove products from cart
-   Update product quantities
-   Cart retrieval by ID or user ID
-   Comprehensive logging with Logstash integration
-   CORS support for cross-origin requests
-   Input validation and error handling

## API Endpoints

### Cart Management

#### Create Cart

```
POST /api/cart
Content-Type: application/json

{
  "userId": "user123"
}
```

#### Get Cart by ID

```
GET /api/cart/:cartId
```

#### Get Cart by User ID

```
GET /api/cart/user/:userId
```

#### Get All Carts (Admin)

```
GET /api/cart
```

### Product Management

#### Add Product to Cart

```
POST /api/cart/:cartId/products
Content-Type: application/json

{
  "id": "prod123",
  "name": "Product Name",
  "price": 29.99,
  "quantity": 2
}
```

#### Update Product Quantity

```
PUT /api/cart/:cartId/products/:productId
Content-Type: application/json

{
  "quantity": 3
}
```

#### Remove Product from Cart

```
DELETE /api/cart/:cartId/products/:productId
```

#### Clear Cart

```
DELETE /api/cart/:cartId
```

### Health Check

```
GET /health
```

## Response Format

### Success Response

```json
{
    "id": "cart-uuid",
    "userId": "user123",
    "items": [
        {
            "id": "prod123",
            "name": "Product Name",
            "price": 29.99,
            "quantity": 2,
            "addedAt": "2024-01-01T00:00:00.000Z"
        }
    ],
    "total": 59.98,
    "createdAt": "2024-01-01T00:00:00.000Z",
    "updatedAt": "2024-01-01T00:00:00.000Z"
}
```

### Error Response

```json
{
    "error": "Error message"
}
```

## Setup and Installation

### Prerequisites

-   Node.js (v14 or higher)
-   Docker and Docker Compose
-   npm or yarn

### Local Development

1. Install dependencies:

```bash
npm install
```

2. Start the service:

```bash
npm run dev
```

The service will be available at `http://localhost:3000`

### Docker Setup

1. Build and start all services:

```bash
docker-compose up --build
```

This will start:

-   Cart service on port 3000
-   Logstash on port 5000
-   Elasticsearch on port 9200
-   Kibana on port 5601

### Environment Variables

| Variable          | Description                          | Default     |
| ----------------- | ------------------------------------ | ----------- |
| `NODE_ENV`        | Environment (development/production) | development |
| `PORT`            | Service port                         | 3000        |
| `LOGSTASH_HOST`   | Logstash host                        | localhost   |
| `LOGSTASH_PORT`   | Logstash port                        | 5000        |
| `LOG_LEVEL`       | Logging level                        | info        |
| `ALLOWED_ORIGINS` | CORS allowed origins                 | \*          |

## Logging

The service uses Winston for logging with Logstash integration:

-   **Console**: Development logs with colors
-   **Logstash**: Structured JSON logs sent to Logstash
-   **File**: Backup logs stored locally

### Log Levels

-   `error`: Errors and exceptions
-   `warn`: Warning messages
-   `info`: General information
-   `debug`: Debug information

### Logstash Integration

Logs are sent to Logstash in JSON format with the following structure:

```json
{
    "level": "info",
    "message": "Cart created",
    "timestamp": "2024-01-01T00:00:00.000Z",
    "service": "cart-service",
    "environment": "development",
    "cartId": "uuid",
    "userId": "user123"
}
```

## Monitoring

### Kibana Dashboard

Access Kibana at `http://localhost:5601` to view logs and create dashboards.

### Health Check

Monitor service health at `http://localhost:3000/health`

## Testing

### Using curl

1. Create a cart:

```bash
curl -X POST http://localhost:3000/api/cart \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123"}'
```

2. Add a product:

```bash
curl -X POST http://localhost:3000/api/cart/CART_ID/products \
  -H "Content-Type: application/json" \
  -d '{"id": "prod123", "name": "Test Product", "price": 29.99, "quantity": 2}'
```

3. Get cart:

```bash
curl http://localhost:3000/api/cart/CART_ID
```

## Architecture

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Client    │───▶│ Cart API    │───▶│ Cart Service│
└─────────────┘    └─────────────┘    └─────────────┘
                          │
                          ▼
                   ┌─────────────┐
                   │   Logstash  │
                   └─────────────┘
                          │
                          ▼
                   ┌─────────────┐
                   │ Elasticsearch│
                   └─────────────┘
                          │
                          ▼
                   ┌─────────────┐
                   │   Kibana    │
                   └─────────────┘
```

## Data Storage

Currently uses in-memory storage (Map) for development. For production, consider:

-   Redis for session storage
-   PostgreSQL/MongoDB for persistent storage
-   Message queues for async processing

## Security Considerations

-   Input validation on all endpoints
-   CORS configuration
-   Rate limiting (recommended for production)
-   Authentication/Authorization (recommended for production)
-   HTTPS in production

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

MIT License
