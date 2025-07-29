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
    """Get logger with trace ID context"""
    trace_id = trace_id_var.get()
    return logger.bind(trace_id=trace_id, service="order-service")

@app.get("/health")
async def health_check():
    """Health check endpoint"""
    log = get_logger()
    log.info("Health check requested")
    return {"status": "healthy", "service": "order-service"}

@app.get("/test")
async def test():
    """Test endpoint that calls user service and returns order data"""
    log = get_logger()
    log.info("Order service test operation started")
    
    # Business logic - order processing
    order_id = "order-789"
    customer_id = "cust-456"
    total_amount = 299.99
    order_status = "processing"
    
    log.info("Order processing initiated", 
             order_id=order_id, 
             customer_id=customer_id, 
             total_amount=total_amount)
    
    # Simulate order business logic
    log.info("Order validation completed")
    log.info("Payment processing initiated")
    log.info("Inventory check completed")
    
    # Call user service to get customer information
    user_data = None
    try:
        log.info("Fetching customer information from user service")
        async with httpx.AsyncClient() as client:
            headers = {"X-Trace-Id": trace_id_var.get()}
            response = await client.get(f"{USER_SERVICE_URL}/userdata", headers=headers)
            response.raise_for_status()
            user_data = response.json()
            log.info("Customer information retrieved successfully")
    except Exception as e:
        log.error("Error fetching customer information", error=str(e))
    
    log.info("Order service test operation completed")
    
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
    log.info("Fetching order", order_id=order_id)
    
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
    
    log.info("Order retrieved successfully", order_id=order_id)
    log.info("Order retrieved successfully", order_id=order_id)
    log.info("Order retrieved successfully", order_id=order_id)
    log.info("Order retrieved successfully", order_id=order_id)
    log.info("Order retrieved successfully", order_id=order_id)
    log.info("Order retrieved successfully", order_id=order_id)
    return order_data

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8084))
    uvicorn.run(app, host="0.0.0.0", port=port) 