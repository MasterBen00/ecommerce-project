# E-commerce Microservices System

A complete microservices-based e-commerce system built with Spring Boot (Java) and FastAPI (Python).

## 🏗️ Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │    │   User Service  │    │ Product Service │
│   (Port: 8000)  │    │   (Port: 8081)  │    │  (Port: 8082)   │
│   Spring Boot   │    │   Spring Boot   │    │  Spring Boot    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │  Order Service  │
                    │  (Port: 8084)   │
                    │    FastAPI      │
                    └─────────────────┘
```

## 🚀 Services Overview

### 1. API Gateway (Spring Boot - Port 8000)
- **Purpose**: Single entry point for all client requests
- **Features**: 
  - Authentication validation
  - Request routing to appropriate services
  - User info extraction and forwarding

### 2. User Service (Spring Boot - Port 8081)
- **Purpose**: User authentication and management
- **Features**:
  - JWT-based authentication
  - User registration and login
  - User info retrieval
- **Database**: MySQL

### 3. Product Service (Spring Boot - Port 8082)
- **Purpose**: Product catalog management
- **Features**:
  - Product listing and details
  - Inventory management
  - Stock reduction
- **Database**: MySQL

### 4. Order Service (FastAPI - Port 8084)
- **Purpose**: Order processing and checkout
- **Features**:
  - Complete checkout flow
  - Order creation and status management
  - Integration with other services
- **Database**: MySQL

## 🔄 Complete Checkout Flow

### Step-by-Step Process:

1. **User Authentication** (API Gateway → User Service)
   - Validate JWT token
   - Extract user information

2. **Product Retrieval** (Order Service → Product Service)
   - Get product details (name, price, stock)

3. **Cart Addition** (Order Service → Cart Service - Mock)
   - Add product to cart (simulated)

4. **Order Creation** (Order Service → Database)
   - Create order record in MySQL

5. **Payment Processing** (Order Service → Payment Service - Mock)
   - Process payment (simulated success)

6. **Order Status Update** (Order Service → Database)
   - Update order status to "PAID"

7. **Inventory Reduction** (Order Service → Product Service)
   - Reduce product stock quantity

## 📋 API Endpoints

### API Gateway Endpoints (All requests go through here)

#### 1. Browse Products
```bash
GET /api/ecommerce/products
Authorization: Bearer <JWT_TOKEN>
```

#### 2. Get Product Details
```bash
GET /api/ecommerce/products/{id}
Authorization: Bearer <JWT_TOKEN>
```

#### 3. Complete Checkout
```bash
POST /api/ecommerce/checkout
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "product_id": 1,
  "quantity": 2
}
```

### User Service Endpoints

#### 1. Register User
```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123"
}
```

#### 2. Login
```bash
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "testuser",
  "password": "password123"
}
```

#### 3. Get Current User Info
```bash
GET /api/auth/me
Authorization: Bearer <JWT_TOKEN>
```

## 🗄️ Database Schema

### User Service Database
```sql
-- Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Roles table
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL
);

-- User roles mapping
CREATE TABLE user_roles (
    user_id BIGINT,
    role_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);
```

### Product Service Database
```sql
-- Products table
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    category VARCHAR(100),
    brand VARCHAR(100),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Order Service Database
```sql
-- Orders table
CREATE TABLE orders (
    id VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## 🔧 Environment Variables

### API Gateway
```properties
user.service.url=http://localhost:8081
product.service.url=http://localhost:8082
order.service.url=http://localhost:8084
```

### User Service
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user_service
spring.datasource.username=root
spring.datasource.password=password
app.jwt-secret=your-secret-key
app.jwt-expiration-milliseconds=86400000
```

### Product Service
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/product_service
spring.datasource.username=root
spring.datasource.password=password
```

### Order Service
```bash
PRODUCT_SERVICE_URL=http://localhost:8082
CART_SERVICE_URL=http://localhost:7005
PAYMENT_SERVICE_URL=http://localhost:7006
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_USER=root
MYSQL_PASSWORD=password
MYSQL_DATABASE=order_service
```

## 🚀 Getting Started

1. **Start MySQL Database**
2. **Start User Service** (Port 8081)
3. **Start Product Service** (Port 8082)
4. **Start Order Service** (Port 8084)
5. **Start API Gateway** (Port 8000)
6. **Run the test script** (see `test-flow.sh` or `test-flow.bat`)

## 📊 Expected Responses

### Successful Checkout Response
```json
{
  "orderId": "uuid-here",
  "status": "PAID",
  "message": "Checkout completed successfully",
  "paymentStatus": "SUCCESS",
  "transactionId": "TXN-uuid-here",
  "productId": 1,
  "quantity": 2,
  "totalAmount": 1999.98,
  "customerName": "testuser"
}
```

## 🔍 Monitoring and Logging

- All services use structured logging
- Trace IDs for request tracking
- Success/failure logs at each step
- Database operation logging

## 🧪 Testing

Use the provided test scripts:
- `test-flow.sh` (Linux/Mac)
- `test-flow.bat` (Windows)

These scripts will:
1. Register a test user
2. Login and get JWT token
3. Browse products
4. Complete checkout
5. Display all responses and logs 