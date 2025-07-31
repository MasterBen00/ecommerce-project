import os
import uuid
import httpx
import structlog
from fastapi import FastAPI, Request, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from contextvars import ContextVar
import logging
import logging.handlers
from pythonjsonlogger import jsonlogger
from datetime import datetime
import json
from pydantic import BaseModel
from typing import Dict, Any, List, Optional
import mysql.connector
from mysql.connector import Error

# Environment detection
ENVIRONMENT = os.getenv("ENVIRONMENT", "development")
IS_DOCKER = os.getenv("DOCKER_ENV", "false").lower() == "true"

# Create logs directory if it doesn't exist
os.makedirs("logs", exist_ok=True)

# Configure structured logging based on environment
if ENVIRONMENT == "production" or IS_DOCKER:
    # Production/Docker: JSON logs to both stdout and file for logstash
    structlog.configure(
        processors=[
            structlog.stdlib.filter_by_level,
            structlog.stdlib.add_logger_name,
            structlog.stdlib.add_log_level,
            structlog.processors.TimeStamper(fmt="iso"),
            structlog.processors.StackInfoRenderer(),
            structlog.processors.format_exc_info,
            structlog.processors.UnicodeDecoder(),
            # Custom processor to add Python-specific fields
            lambda logger, method_name, event_dict: {
                **event_dict,
                "service_name": "order-service",
                "language": "python",
                "framework": "fastapi",
                "log_format": "snake_case"
            },
            structlog.processors.JSONRenderer()
        ],
        context_class=dict,
        logger_factory=structlog.stdlib.LoggerFactory(),
        wrapper_class=structlog.stdlib.BoundLogger,
        cache_logger_on_first_use=True,
    )
    
    # Add file handler for logstash even in production
    file_handler = logging.handlers.RotatingFileHandler(
        "logs/order-service.log",
        maxBytes=10*1024*1024,  # 10MB
        backupCount=5
    )
    file_handler.setFormatter(logging.Formatter(
        '%(message)s'  # Just the JSON message for logstash
    ))
    
    # Configure root logger to write to both stdout and file
    root_logger = logging.getLogger()
    root_logger.setLevel(logging.INFO)
    root_logger.addHandler(file_handler)
    
else:
    # Development: Console + File logging
    # Configure standard logging for file output
    file_handler = logging.handlers.RotatingFileHandler(
        "logs/order-service.log",
        maxBytes=10*1024*1024,  # 10MB
        backupCount=5
    )
    file_handler.setFormatter(logging.Formatter(
        '%(asctime)s - %(name)s - %(levelname)s - %(message)s'
    ))
    
    # Configure console logging
    console_handler = logging.StreamHandler()
    console_handler.setFormatter(logging.Formatter(
        '%(asctime)s - %(name)s - %(levelname)s - %(message)s'
    ))
    
    # Configure root logger
    root_logger = logging.getLogger()
    root_logger.setLevel(logging.INFO)
    root_logger.addHandler(file_handler)
    root_logger.addHandler(console_handler)
    
    # Configure structured logging
    structlog.configure(
        processors=[
            structlog.stdlib.filter_by_level,
            structlog.stdlib.add_logger_name,
            structlog.stdlib.add_log_level,
            structlog.stdlib.PositionalArgumentsFormatter(),
            structlog.processors.TimeStamper(fmt="iso"),
            structlog.processors.StackInfoRenderer(),
            structlog.processors.format_exc_info,
            structlog.processors.UnicodeDecoder(),
            # Custom processor to add Python-specific fields
            lambda logger, method_name, event_dict: {
                **event_dict,
                "service_name": "order-service",
                "language": "python",
                "framework": "fastapi",
                "log_format": "snake_case"
            },
            structlog.processors.JSONRenderer()
        ],
        context_class=dict,
        logger_factory=structlog.stdlib.LoggerFactory(),
        wrapper_class=structlog.stdlib.BoundLogger,
        cache_logger_on_first_use=True,
    )

# Create logger
logger = structlog.get_logger()

# Context variable for trace ID
trace_id_var: ContextVar[str] = ContextVar('trace_id', default='')

app = FastAPI(title="Order Service", version="1.0.0")

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Service URLs from environment variables
USER_SERVICE_URL = os.getenv("USER_SERVICE_URL", "http://localhost:8081")
PRODUCT_SERVICE_URL = os.getenv("PRODUCT_SERVICE_URL", "http://localhost:8082")
CART_SERVICE_URL = os.getenv("CART_SERVICE_URL", "http://localhost:7005")
PAYMENT_SERVICE_URL = os.getenv("PAYMENT_SERVICE_URL", "http://localhost:7006")

# MySQL Configuration
MYSQL_HOST = os.getenv("MYSQL_HOST", "localhost")
MYSQL_PORT = int(os.getenv("MYSQL_PORT", "3309"))
MYSQL_USER = os.getenv("MYSQL_USER", "myuser")
MYSQL_PASSWORD = os.getenv("MYSQL_PASSWORD", "secret")
MYSQL_DATABASE = os.getenv("MYSQL_DATABASE", "order_db")

def get_db_connection():
    """Get MySQL database connection"""
    try:
        # First try to connect without specifying database
        connection = mysql.connector.connect(
            host=MYSQL_HOST,
            port=MYSQL_PORT,
            user=MYSQL_USER,
            password=MYSQL_PASSWORD
        )
        
        cursor = connection.cursor()
        
        # Create database if it doesn't exist
        cursor.execute(f"CREATE DATABASE IF NOT EXISTS {MYSQL_DATABASE}")
        cursor.execute(f"USE {MYSQL_DATABASE}")
        
        # Create orders table if it doesn't exist
        create_orders_table = """
        CREATE TABLE IF NOT EXISTS orders (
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
        )
        """
        
        cursor.execute(create_orders_table)
        connection.commit()
        
        logger.info(f"Connected to MySQL database: {MYSQL_DATABASE}")
        return connection
        
    except Error as e:
        logger.error(f"Error connecting to MySQL: {e}")
        logger.error("Please ensure MySQL is running and credentials are correct")
        logger.error(f"Host: {MYSQL_HOST}, Port: {MYSQL_PORT}, User: {MYSQL_USER}, Database: {MYSQL_DATABASE}")
        raise HTTPException(status_code=500, detail="Database connection failed")

def init_database():
    """Initialize database tables"""
    try:
        connection = get_db_connection()
        logger.info("Database initialized successfully")
        connection.close()
    except Exception as e:
        logger.error(f"Error initializing database: {e}")
        # Don't raise exception here, let the service start and handle DB errors gracefully

# Initialize database on startup
init_database()

# Pydantic models
class OrderItem(BaseModel):
    product_id: int
    product_name: str
    quantity: int
    unit_price: float
    total_price: float

class CreateOrderRequest(BaseModel):
    customer_id: str
    customer_name: str
    items: List[OrderItem]
    total_amount: float
    status: str = "PENDING"

class UpdateOrderStatusRequest(BaseModel):
    status: str

class CompleteFlowRequest(BaseModel):
    product_id: int
    quantity: int

@app.middleware("http")
async def trace_id_middleware(request: Request, call_next):
    """Middleware to handle trace ID propagation"""
    # Get trace ID from request headers or generate new one
    trace_id = request.headers.get("X-Trace-Id", str(uuid.uuid4()))
    
    # Set trace ID in context
    trace_id_var.set(trace_id)
    
    # Add trace ID to response headers
    response = await call_next(request)
    response.headers["X-Trace-Id"] = trace_id
    
    return response

def get_logger():
    """Get logger with trace ID context and Python-specific fields"""
    trace_id = trace_id_var.get()
    return logger.bind(
        trace_id=trace_id, 
        service_name="order-service",
        language="python",
        framework="fastapi",
        log_format="snake_case"
    )

@app.get("/")
async def root():
    return {"message": "Order Service is running"}

@app.get("/health")
async def health_check():
    """Health check endpoint"""
    log = get_logger()
    log.info("health_check_requested", trace_id=trace_id_var.get())
    return {"status": "healthy", "service": "order-service"}

@app.get("/test")
async def test():
    """Test endpoint that calls user service and returns order data"""
    log = get_logger()
    trace_id = trace_id_var.get()
    log.info("order_service_test_operation_started", trace_id=trace_id)
    
    # Business logic - order processing
    order_id = "order-789"
    customer_id = "cust-456"
    total_amount = 299.99
    order_status = "processing"
    
    log.info("order_processing_initiated", 
             trace_id=trace_id,
             order_id=order_id, 
             customer_id=customer_id, 
             total_amount=total_amount,
             order_status=order_status)
    
    # Simulate order business logic
    log.info("order_validation_completed", trace_id=trace_id, order_id=order_id)
    log.info("payment_processing_initiated", trace_id=trace_id, order_id=order_id, amount=total_amount)
    log.info("inventory_check_completed", trace_id=trace_id, order_id=order_id)
    
    # Call user service to get customer information
    user_data = None
    try:
        log.info("fetching_customer_information", trace_id=trace_id, customer_id=customer_id)
        async with httpx.AsyncClient() as client:
            headers = {"X-Trace-Id": trace_id}
            response = await client.get(f"{USER_SERVICE_URL}/userdata", headers=headers)
            response.raise_for_status()
            user_data = response.json()
            log.info("customer_information_retrieved_successfully", trace_id=trace_id, customer_id=customer_id)
    except Exception as e:
        log.error("error_fetching_customer_information", 
                 trace_id=trace_id,
                 customer_id=customer_id, 
                 error_message=str(e),
                 error_type=type(e).__name__)
    
    log.info("order_service_test_operation_completed", trace_id=trace_id, order_id=order_id)
    
    return {
        "service": "order-service",
        "message": "Order processed successfully",
        "order_id": order_id,
        "customer_id": customer_id,
        "total_amount": total_amount,
        "order_status": order_status,
        "customer_data": user_data
    }

@app.get("/orders/{order_id}")
async def get_order(order_id: str):
    """Get order by ID"""
    log = get_logger()
    trace_id = trace_id_var.get()
    log.info("fetching_order_by_id", trace_id=trace_id, order_id=order_id)
    
    # Simulate order retrieval
    order_data = {
        "order_id": order_id,
        "customer_id": "cust-123",
        "items": [
            {"product_id": "prod-1", "quantity": 2, "price": 99.99},
            {"product_id": "prod-2", "quantity": 1, "price": 149.99}
        ],
        "total_amount": 349.97,
        "status": "completed"
    }
    
    log.info("order_retrieved_successfully", 
             trace_id=trace_id,
             order_id=order_id, 
             customer_id=order_data["customer_id"],
             total_amount=order_data["total_amount"],
             item_count=len(order_data["items"]))
    
    # Generate multiple log entries for testing
    for i in range(5):
        log.info("order_processing_step", 
                 trace_id=trace_id,
                 order_id=order_id, 
                 step_number=i+1, 
                 step_name=f"processing_step_{i+1}")
    
    return order_data

@app.get("/mask")
async def mask_sensitive_data():
    """Endpoint to demonstrate masking sensitive data"""
    log = get_logger()
    trace_id = trace_id_var.get()

    for i in range(7):
        username = f"user_{i+1}"
        phone = f"+1234567890{i}"
        email = f"user{i+1}@example.com"
        log.info(
            f"sensitive_data_log: username={username}, phone={phone}, email={email}",
            trace_id=trace_id
        )
    return {"message": "Sensitive data logs generated"}

@app.post("/api/orders")
async def create_order(request: CreateOrderRequest):
    """Create a new order"""
    log = get_logger()
    trace_id = trace_id_var.get()
    log.info("order_creation_requested", trace_id=trace_id)
    
    try:
        connection = get_db_connection()
        cursor = connection.cursor()
        
        order_id = str(uuid.uuid4())
        
        # Insert order into database
        insert_query = """
        INSERT INTO orders (id, customer_id, customer_name, product_id, product_name, 
                           quantity, unit_price, total_amount, status)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        
        # For simplicity, we'll insert the first item from the list
        item = request.items[0] if request.items else None
        if not item:
            raise HTTPException(status_code=400, detail="Order must have at least one item")
        
        values = (
            order_id,
            request.customer_id,
            request.customer_name,
            item.product_id,
            item.product_name,
            item.quantity,
            item.unit_price,
            request.total_amount,
            request.status
        )
        
        cursor.execute(insert_query, values)
        connection.commit()
        
        log.info(f"Order created with ID: {order_id}")
        
        return {
            "order_id": order_id,
            "customer_id": request.customer_id,
            "customer_name": request.customer_name,
            "items": [item.dict() for item in request.items],
            "total_amount": request.total_amount,
            "status": request.status,
            "created_at": datetime.now().isoformat()
        }
        
    except Error as e:
        log.error(f"Database error: {e}")
        raise HTTPException(status_code=500, detail="Failed to create order")
    except Exception as e:
        log.error("order_creation_failed", 
                 trace_id=trace_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=400, detail="Failed to create order")
    finally:
        if connection.is_connected():
            cursor.close()
            connection.close()

@app.patch("/api/orders/{order_id}/status")
async def update_order_status(order_id: str, request: UpdateOrderStatusRequest):
    """Update order status"""
    log = get_logger()
    trace_id = trace_id_var.get()
    log.info("order_status_update_requested", trace_id=trace_id, order_id=order_id, new_status=request.status)
    
    try:
        connection = get_db_connection()
        cursor = connection.cursor()
        
        update_query = "UPDATE orders SET status = %s WHERE id = %s"
        cursor.execute(update_query, (request.status, order_id))
        
        if cursor.rowcount == 0:
            raise HTTPException(status_code=404, detail="Order not found")
        
        connection.commit()
        log.info("order_status_updated_successfully", 
                 trace_id=trace_id, 
                 order_id=order_id, 
                 new_status=request.status)
        
        return {
            "orderId": order_id,
            "status": request.status,
            "message": "Order status updated successfully"
        }
        
    except Error as e:
        log.error(f"Database error: {e}")
        raise HTTPException(status_code=500, detail="Failed to update order status")
    except Exception as e:
        log.error("order_status_update_failed", 
                 trace_id=trace_id,
                 order_id=order_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=400, detail="Failed to update order status")
    finally:
        if connection.is_connected():
            cursor.close()
            connection.close()

@app.post("/api/orders/checkout")
async def checkout(request: CompleteFlowRequest, req: Request):
    """Complete checkout flow: get product, add to cart, create order, process payment, update status, reduce inventory"""
    log = get_logger()
    trace_id = trace_id_var.get()
    try:
        # Get user info from headers (sent by API Gateway)
        user_id = req.headers.get("X-User-Id", "unknown")
        username = req.headers.get("X-Username", "unknown")
        
        log.info(f"Starting checkout flow for user: {username} (ID: {user_id})")
        log.info(f"Product: {request.product_id}, Quantity: {request.quantity}")
        
        # Step 1: Get product details from Product Service
        log.info("Step 1: Getting product details from Product Service")
        product_response = httpx.get(f"{PRODUCT_SERVICE_URL}/api/products/{request.product_id}")
        if product_response.status_code != 200:
            raise HTTPException(status_code=404, detail="Product not found")
        
        product_data = product_response.json()
        log.info(f"Product retrieved: {product_data['name']} - Price: ${product_data['price']}")
        
        # Step 2: Mock adding to cart
        log.info("Step 2: Adding product to cart (mock)")
        cart_response = httpx.post(f"{CART_SERVICE_URL}/cart/add", json={
            "product_id": request.product_id,
            "quantity": request.quantity,
            "user_id": user_id
        })
        log.info(f"Cart API called - Status: {cart_response.status_code}")
        
        # Step 3: Create order in database
        log.info("Step 3: Creating order in database")
        connection = get_db_connection()
        cursor = connection.cursor()
        
        order_id = str(uuid.uuid4())
        total_amount = product_data["price"] * request.quantity
        
        insert_query = """
        INSERT INTO orders (id, customer_id, customer_name, product_id, product_name, 
                           quantity, unit_price, total_amount, status)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        
        values = (
            order_id,
            user_id,
            username,
            request.product_id,
            product_data["name"],
            request.quantity,
            product_data["price"],
            total_amount,
            "PENDING"
        )
        
        cursor.execute(insert_query, values)
        connection.commit()
        log.info(f"Order created with ID: {order_id}")
        
        # Step 4: Mock payment processing
        log.info("Step 4: Processing payment (mock)")
        payment_response = httpx.post(f"{PAYMENT_SERVICE_URL}/payment/process", json={
            "order_id": order_id,
            "amount": total_amount,
            "payment_method": "credit_card"
        })
        log.info(f"Payment API called - Status: {payment_response.status_code}")
        
        # Step 5: Update order status to PAID
        log.info("Step 5: Updating order status to PAID")
        update_query = "UPDATE orders SET status = %s WHERE id = %s"
        cursor.execute(update_query, ("PAID", order_id))
        connection.commit()
        log.info(f"Order {order_id} status updated to PAID")
        
        # Step 6: Reduce product inventory
        log.info("Step 6: Reducing product inventory")
        inventory_response = httpx.patch(
            f"{PRODUCT_SERVICE_URL}/api/products/{request.product_id}/reduce",
            json={
                "productId": request.product_id,
                "quantity": request.quantity,
                "orderId": order_id
            }
        )
        log.info(f"Inventory reduction API called - Status: {inventory_response.status_code}")
        
        log.info("Checkout flow completed successfully!")
        
        return {
            "orderId": order_id,
            "status": "PAID",
            "message": "Checkout completed successfully",
            "paymentStatus": "SUCCESS",
            "transactionId": f"TXN-{uuid.uuid4()}",
            "productId": request.product_id,
            "quantity": request.quantity,
            "totalAmount": total_amount,
            "customerName": username
        }
        
    except Error as e:
        log.error(f"Database error: {e}")
        raise HTTPException(status_code=500, detail=f"Checkout failed: {str(e)}")
    except Exception as e:
        log.error(f"Error in checkout flow: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Checkout failed: {str(e)}")
    finally:
        if connection.is_connected():
            cursor.close()
            connection.close()

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8084))
    uvicorn.run(app, host="0.0.0.0", port=port) 