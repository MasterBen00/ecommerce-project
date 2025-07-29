FROM python:3.11-slim

WORKDIR /app

# Copy requirements first for better caching
COPY requirements.txt .

# Install dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Copy application code
COPY main.py .

# Create logs directory with proper permissions
RUN mkdir -p logs && chmod 755 logs

# Expose port
EXPOSE 8084

# Run the application
CMD ["python", "main.py"] 