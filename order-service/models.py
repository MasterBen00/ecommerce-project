from pydantic import BaseModel
from typing import List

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