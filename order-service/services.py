import httpx
import uuid
from datetime import datetime
from fastapi import HTTPException
from mysql.connector import Error
from database import get_db_connection
from models import CreateOrderRequest, UpdateOrderStatusRequest, CompleteFlowRequest
import os

# Service URLs
PRODUCT_SERVICE_URL = os.getenv("PRODUCT_SERVICE_URL", "http://localhost:8082")
CART_SERVICE_URL = os.getenv("CART_SERVICE_URL", "http://localhost:7005")
PAYMENT_SERVICE_URL = os.getenv("PAYMENT_SERVICE_URL", "http://localhost:7006")

class OrderService:
    @staticmethod
    async def create_order(request: CreateOrderRequest, log, trace_id):
        """Create a new order"""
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
        finally:
            if connection.is_connected():
                cursor.close()
                connection.close()

    @staticmethod
    async def update_order_status(order_id: str, request: UpdateOrderStatusRequest, log, trace_id):
        """Update order status"""
        try:
            connection = get_db_connection()
            cursor = connection.cursor()
            
            update_query = "UPDATE orders SET status = %s WHERE id = %s"
            cursor.execute(update_query, (request.status, order_id))
            
            if cursor.rowcount == 0:
                raise HTTPException(status_code=404, detail="Order not found")
            
            connection.commit()
            log.info(f"Order {order_id} status updated to {request.status}")
            
            return {"message": f"Order status updated to {request.status}"}
            
        except Error as e:
            log.error(f"Database error: {e}")
            raise HTTPException(status_code=500, detail="Failed to update order status")
        finally:
            if connection.is_connected():
                cursor.close()
                connection.close()

    @staticmethod
    async def checkout(request: CompleteFlowRequest, user_id: str, username: str, log, trace_id):
        """Complete checkout flow"""
        connection = None
        try:
            log.info(f"Starting checkout flow for user: {username} (ID: {user_id})")
            log.info(f"Product: {request.product_id}, Quantity: {request.quantity}")
            
            # Step 1: Get product details from Product Service
            log.info("Step 1: Getting product details from Product Service")
            async with httpx.AsyncClient() as client:
                headers = {"X-Trace-Id": trace_id}
                response = await client.get(f"{PRODUCT_SERVICE_URL}/api/products/{request.product_id}", headers=headers)
                response.raise_for_status()
                product_data = response.json()
                log.info(f"Product retrieved: {product_data.get('name')} - Price: ${product_data.get('price')}")
            
            # Step 2: Mock adding to cart
            log.info("Step 2: Adding product to cart (mock)")
            log.info(f"Cart service call: {CART_SERVICE_URL}/cart/add")
            log.info("Product added to cart successfully")
            
            # Step 3: Create order in database
            log.info("Step 3: Creating order in database")
            connection = get_db_connection()
            cursor = connection.cursor()
            
            order_id = str(uuid.uuid4())
            total_amount = product_data.get("price", 0) * request.quantity
            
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
                product_data.get("name"),
                request.quantity,
                product_data.get("price"),
                total_amount,
                "PENDING"
            )
            
            cursor.execute(insert_query, values)
            connection.commit()
            log.info(f"Order created with ID: {order_id}")
            
            # Step 4: Mock payment processing
            log.info("Step 4: Processing payment (mock)")
            log.info(f"Payment service call: {PAYMENT_SERVICE_URL}/payment/process")
            log.info("Payment processed successfully")
            
            # Step 5: Update order status to PAID
            log.info("Step 5: Updating order status to PAID")
            update_query = "UPDATE orders SET status = %s WHERE id = %s"
            cursor.execute(update_query, ("PAID", order_id))
            connection.commit()
            log.info(f"Order {order_id} status updated to PAID")
            
            # Step 6: Reduce product inventory
            log.info("Step 6: Reducing product inventory")
            async with httpx.AsyncClient() as client:
                headers = {"X-Trace-Id": trace_id}
                response = await client.patch(
                    f"{PRODUCT_SERVICE_URL}/api/products/{request.product_id}/reduce",
                    json={
                        "productId": request.product_id,
                        "quantity": request.quantity,
                        "orderId": order_id
                    },
                    headers=headers
                )
                response.raise_for_status()
                log.info(f"Inventory reduced for product {request.product_id}")
            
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
            if connection and connection.is_connected():
                cursor.close()
                connection.close() 