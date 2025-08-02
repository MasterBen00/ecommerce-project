from fastapi import APIRouter, HTTPException, Request, Query
from models import CreateOrderRequest, UpdateOrderStatusRequest, CompleteFlowRequest
from services import OrderService
from utils import get_logger, trace_id_var

router = APIRouter()

@router.get("/")
async def root():
    return {"message": "Order Service is running"}

@router.get("/health")
async def health_check():
    return {"status": "healthy", "service": "order-service"}

@router.get("/test")
async def health_check():
    log = get_logger()
    trace_id = trace_id_var.get()

    log.info("order service health ok", trace_id=trace_id)
    return {"status": "healthy", "service": "order-service", "trace_id": trace_id}

@router.post("/api/orders")
async def create_order(request: CreateOrderRequest):
    """Create a new order"""
    log = get_logger()
    trace_id = trace_id_var.get()
    
    try:
        return await OrderService.create_order(request, log, trace_id)
    except Exception as e:
        log.error("order_creation_failed", 
                 trace_id=trace_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=400, detail="Failed to create order")

@router.patch("/api/orders/{order_id}/status")
async def update_order_status(order_id: str, request: UpdateOrderStatusRequest):
    """Update order status"""
    log = get_logger()
    trace_id = trace_id_var.get()
    
    try:
        return await OrderService.update_order_status(order_id, request, log, trace_id)
    except Exception as e:
        log.error("order_status_update_failed", 
                 trace_id=trace_id,
                 order_id=order_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=400, detail="Failed to update order status")

@router.post("/api/orders/checkout")
async def checkout(request: CompleteFlowRequest, req: Request, fail: bool = Query(False)):
    """Complete checkout flow: get product, add to cart, create order, process payment, update status, reduce inventory"""
    log = get_logger()
    trace_id = trace_id_var.get()
    
    try:
        # Get user info from headers (sent by API Gateway)
        user_id = req.headers.get("X-User-Id", "unknown")
        username = req.headers.get("X-Username", "unknown")
        
        return await OrderService.checkout(request, user_id, username, log, trace_id, fail)

    except Exception as e:
        log.error("checkout_flow_failed", 
                 trace_id=trace_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=500, detail=f"Checkout failed: {str(e)}")

@router.post("/api/orders/checkout-withoutpayment")
async def checkout_without_payment(request: CompleteFlowRequest, req: Request, fail: bool = Query(False)):
    """Complete checkout flow without payment processing - creates anomaly scenario"""
    log = get_logger()
    trace_id = trace_id_var.get()
    
    try:
        # Get user info from headers (sent by API Gateway)
        user_id = req.headers.get("X-User-Id", "unknown")
        username = req.headers.get("X-Username", "unknown")
        
        return await OrderService.checkout_without_payment(request, user_id, username, log, trace_id, fail)

    except Exception as e:
        log.error("checkout_without_payment_flow_failed", 
                 trace_id=trace_id,
                 error_message=str(e),
                 error_type=type(e).__name__)
        raise HTTPException(status_code=500, detail=f"Checkout without payment failed: {str(e)}")
