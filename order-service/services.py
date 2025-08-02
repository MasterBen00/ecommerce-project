import httpx
import uuid
from datetime import datetime
from fastapi import HTTPException
from mysql.connector import Error
from database import get_db_connection
from models import CreateOrderRequest, UpdateOrderStatusRequest, CompleteFlowRequest
import os
import asyncio

# Service URLs
PRODUCT_SERVICE_URL = os.getenv("PRODUCT_SERVICE_URL", "http://localhost:8082")
CART_SERVICE_URL = os.getenv("CART_SERVICE_URL", "http://localhost:3001")
PAYMENT_SERVICE_URL = os.getenv("PAYMENT_SERVICE_URL", "http://localhost:8001")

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
    async def checkout(request: CompleteFlowRequest, user_id: str, username: str, log, trace_id, fail: bool = False):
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
            
            # Step 2: Add product to cart via Cart Service
            log.info("Step 2: Adding product to cart")
            async with httpx.AsyncClient() as client:
                headers = {"X-Trace-Id": trace_id}

                # First, create/get cart for user
                log.info(f"Creating/getting cart for user: {user_id}")
                cart_response = await client.post(
                    f"{CART_SERVICE_URL}/api/cart",
                    json={"userId": user_id},
                    headers=headers
                )
                cart_response.raise_for_status()
                cart_data = cart_response.json()
                cart_id = cart_data.get("id") or cart_data.get("cartId")
                log.info(f"Cart ID: {cart_id}")

                # Then, add product to cart
                log.info(f"Adding product {request.product_id} to cart {cart_id}")
                product_payload = {
                    "id": request.product_id,
                    "name": product_data.get("name"),
                    "price": product_data.get("price"),
                    "quantity": request.quantity
                }

                add_product_response = await client.post(
                    f"{CART_SERVICE_URL}/api/cart/{cart_id}/products",
                    json=product_payload,
                    headers=headers
                )
                add_product_response.raise_for_status()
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
            
            # Step 4: Process payment via Payment Service
            log.info("Step 4: Processing payment")

            # Add delay if fail parameter is True
            if fail:
                await asyncio.sleep(3)


            async with httpx.AsyncClient() as client:
                headers = {"X-Trace-Id": trace_id}

                # Create payment
                log.info("Creating payment request")
                payment_payload = {
                    "name": username,
                    "email": f"{username}@example.com",  # You may want to get real email from user data
                    "amount": total_amount,
                    "currency": "USD",
                    "description": f"Order payment for {product_data.get('name')} x{request.quantity}",
                    "payment_method": "card"  # You may want to get this from request
                }

                payment_response = await client.post(
                    f"{PAYMENT_SERVICE_URL}/api/payments",
                    json=payment_payload,
                    headers=headers
                )
                payment_response.raise_for_status()
                payment_data = payment_response.json()
                transaction_id = payment_data.get("data", {}).get("transaction_id")
                log.info(f"Payment created with transaction ID: {transaction_id}")

                # Process payment
                log.info("Processing payment")
                process_payload = {
                    "transaction_id": transaction_id
                }

                process_response = await client.post(
                    f"{PAYMENT_SERVICE_URL}/api/payments/process",
                    json=process_payload,
                    headers=headers
                )
                process_response.raise_for_status()
                process_data = process_response.json()
                payment_status = process_data.get("data", {}).get("status")
                log.info(f"Payment processing result: {payment_status}")

                # Check payment status and update order accordingly
                if payment_status == "completed":
                    log.info("Payment completed successfully")
                    final_order_status = "PAID"
                elif payment_status == "failed":
                    log.error("Payment failed")
                    final_order_status = "PAYMENT_FAILED"
                    # Update order status to failed and return error
                    update_query = "UPDATE orders SET status = %s WHERE id = %s"
                    cursor.execute(update_query, (final_order_status, order_id))
                    connection.commit()
                    raise HTTPException(status_code=400, detail="Payment processing failed")
                else:
                    log.warning(f"Unknown payment status: {payment_status}")
                    final_order_status = "PAYMENT_PENDING"

            # Step 5: Update order status based on payment result
            log.info(f"Step 5: Updating order status to {final_order_status}")
            update_query = "UPDATE orders SET status = %s WHERE id = %s"
            cursor.execute(update_query, (final_order_status, order_id))
            connection.commit()
            log.info(f"Order {order_id} status updated to {final_order_status}")

            # Only proceed with inventory reduction if payment was successful
            if final_order_status == "PAID":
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
                "status": final_order_status,
                "message": "Checkout completed successfully" if final_order_status == "PAID" else f"Checkout completed with status: {final_order_status}",
                "paymentStatus": "SUCCESS" if final_order_status == "PAID" else "FAILED",
                "transactionId": transaction_id,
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

    @staticmethod
    async def checkout_without_payment(request: CompleteFlowRequest, user_id: str, username: str, log, trace_id, fail: bool = False):
        """Complete checkout flow without payment processing - creates anomaly scenario"""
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
            
            # Step 2: Add product to cart via Cart Service
            log.info("Step 2: Adding product to cart")
            async with httpx.AsyncClient() as client:
                headers = {"X-Trace-Id": trace_id}

                # First, create/get cart for user
                log.info(f"Creating/getting cart for user: {user_id}")
                cart_response = await client.post(
                    f"{CART_SERVICE_URL}/api/cart",
                    json={"userId": user_id},
                    headers=headers
                )
                cart_response.raise_for_status()
                cart_data = cart_response.json()
                cart_id = cart_data.get("id") or cart_data.get("cartId")
                log.info(f"Cart ID: {cart_id}")

                # Then, add product to cart
                log.info(f"Adding product {request.product_id} to cart {cart_id}")
                product_payload = {
                    "id": request.product_id,
                    "name": product_data.get("name"),
                    "price": product_data.get("price"),
                    "quantity": request.quantity
                }

                add_product_response = await client.post(
                    f"{CART_SERVICE_URL}/api/cart/{cart_id}/products",
                    json=product_payload,
                    headers=headers
                )
                add_product_response.raise_for_status()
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
            
            # Step 4: Process payment (ANOMALY: Actually skipping payment but logging as if it was processed)
            # log.info("Step 4: Processing payment")
            
            # Add delay if fail parameter is True
            if fail:
                await asyncio.sleep(3)

            # ANOMALY: Skip payment processing but log as if it was successful
            # log.info("Payment processing completed successfully")
            final_order_status = "PAID"
            
            # Step 5: Update order status
            log.info(f"Step 5: Updating order status to {final_order_status}")
            update_query = "UPDATE orders SET status = %s WHERE id = %s"
            cursor.execute(update_query, (final_order_status, order_id))
            connection.commit()
            log.info(f"Order {order_id} status updated to {final_order_status}")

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
                "status": final_order_status,
                "message": "Checkout completed successfully",
                "paymentStatus": "SUCCESS",
                "transactionId": "PAYMENT_PROCESSED",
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
