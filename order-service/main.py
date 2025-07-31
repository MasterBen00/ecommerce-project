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

@app.post("/orders")
async def create_order(request: Request):
    """Create a new order"""
    log = get_logger()
    trace_id = trace_id_var.get()
    log.info("order_creation_requested", trace_id=trace_id)
    
    try:
        order_data = await request.json()
        order_id = str(uuid.uuid4())
        
        log.info("order_creation_initiated", 
                 trace_id=trace_id,
                 order_id=order_id,
                 customer_id=order_data.get("customer_id"),
                 item_count=len(order_data.get("items", [])))
        
        # Simulate order creation process
        log.info("order_validation_started", trace_id=trace_id, order_id=order_id)
        log.info("payment_authorization_requested", trace_id=trace_id, order_id=order_id)
        log.info("inventory_reservation_started", trace_id=trace_id, order_id=order_id)
        log.info("order_creation_completed", trace_id=trace_id, order_id=order_id)
        
        return {
            "order_id": order_id,
            "status": "created",
            "message": "Order created successfully"
        }
        
    except Exception as e:
        log.error("order_creation_failed", 
                 trace_id=trace_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=400, detail="Failed to create order")

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8084))
    uvicorn.run(app, host="0.0.0.0", port=port) 