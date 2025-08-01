import logging
import uuid
from contextvars import ContextVar
from fastapi import Request
import structlog

# Context variable for trace ID
trace_id_var: ContextVar[str] = ContextVar('trace_id', default='')

def get_logger():
    """Get structured logger with trace ID context"""
    logger = structlog.get_logger()
    trace_id = trace_id_var.get()
    if trace_id:
        logger = logger.bind(trace_id=trace_id)
    return logger

def generate_trace_id():
    """Generate a unique trace ID"""
    return str(uuid.uuid4())

async def trace_id_middleware(request: Request, call_next):
    """Middleware to add trace ID to requests"""
    trace_id = request.headers.get("X-Trace-Id", generate_trace_id())
    trace_id_var.set(trace_id)
    
    # Add trace ID to response headers
    response = await call_next(request)
    response.headers["X-Trace-Id"] = trace_id
    
    return response 