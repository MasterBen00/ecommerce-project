import os
import mysql.connector
from mysql.connector import Error
from fastapi import HTTPException
import logging

logger = logging.getLogger(__name__)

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