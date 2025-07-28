#!/bin/bash

# Simple log forwarder script
# This script tails the log file and forwards new entries to the log receiver service

LOG_FILE="logs/product-service.log"
LOG_RECEIVER_URL="http://localhost:8083/logs/ingest"

echo "Starting log forwarder for $LOG_FILE"

# Create logs directory if it doesn't exist
mkdir -p logs

# Function to forward a log line
forward_log() {
    local line="$1"
    
    # Skip empty lines
    if [[ -z "$line" ]]; then
        return
    fi
    
    # Forward the log entry
    curl -s -X POST "$LOG_RECEIVER_URL" \
        -H "Content-Type: application/json" \
        -d "$line" > /dev/null 2>&1
    
    if [[ $? -eq 0 ]]; then
        echo "Forwarded log entry"
    else
        echo "Failed to forward log entry"
    fi
}

# Tail the log file and forward new entries
tail -f "$LOG_FILE" | while read line; do
    forward_log "$line"
done 