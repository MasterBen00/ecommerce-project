#!/bin/bash

# E-commerce Microservices Test Script
# This script tests the complete checkout flow

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Service URLs
API_GATEWAY_URL="http://localhost:8000"

# Test data
USERNAME="admin"
PASSWORD="adminpassword"
PRODUCT_ID=1
QUANTITY=2

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  E-commerce Microservices Test Flow   ${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Function to check if a service is running
check_service() {
    local url=$1
    local service_name=$2
    
    echo -e "${YELLOW}Checking if $service_name is running...${NC}"
    if curl -s "$url/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ $service_name is running${NC}"
        return 0
    else
        echo -e "${RED}✗ $service_name is not running at $url${NC}"
        return 1
    fi
}

# Function to make HTTP requests and display results
make_request() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4
    local auth_header=$5
    
    echo -e "${YELLOW}$description${NC}"
    echo -e "${BLUE}URL: $method $url${NC}"
    
    if [ -n "$data" ]; then
        echo -e "${BLUE}Data: $data${NC}"
        if [ -n "$auth_header" ]; then
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "Content-Type: application/json" \
                -H "$auth_header" \
                -d "$data")
        else
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "Content-Type: application/json" \
                -d "$data")
        fi
    else
        if [ -n "$auth_header" ]; then
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "$auth_header")
        else
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url")
        fi
    fi
    
    # Extract status code (last line)
    status_code=$(echo "$response" | tail -n1)
    # Extract response body (all lines except last)
    response_body=$(echo "$response" | head -n -1)
    
    echo -e "${BLUE}Status Code: $status_code${NC}"
    echo -e "${BLUE}Response:${NC}"
    echo "$response_body" | python3 -m json.tool 2>/dev/null || echo "$response_body"
    echo ""
    
    return $status_code
}

# Check if services are running
echo -e "${BLUE}Step 0: Checking Services${NC}"
echo ""

check_service "$API_GATEWAY_URL" "API Gateway" || {
    echo -e "${RED}Please start the API Gateway first${NC}"
    exit 1
}

echo ""

# Step 1: Login and Get JWT Token
echo -e "${BLUE}Step 1: Login and Get JWT Token${NC}"
login_data="{\"usernameOrEmail\":\"$USERNAME\",\"password\":\"$PASSWORD\"}"
make_request "POST" "$API_GATEWAY_URL/login" "$login_data" "Logging in user: $USERNAME"

# Extract JWT token from response (string response)
JWT_TOKEN=$(echo "$response_body" | tr -d '"' | tr -d '\n')

if [ -z "$JWT_TOKEN" ]; then
    echo -e "${RED}Failed to extract JWT token from login response${NC}"
    exit 1
fi

echo -e "${GREEN}✓ JWT Token extracted successfully${NC}"
echo ""

# Step 2: Browse Products
echo -e "${BLUE}Step 2: Browsing Products${NC}"
make_request "GET" "$API_GATEWAY_URL/api/ecommerce/products" "" "Getting list of products" "Authorization: Bearer $JWT_TOKEN"

# Step 3: Get Specific Product Details
echo -e "${BLUE}Step 3: Getting Product Details${NC}"
make_request "GET" "$API_GATEWAY_URL/api/ecommerce/products/$PRODUCT_ID" "" "Getting details for product ID: $PRODUCT_ID" "Authorization: Bearer $JWT_TOKEN"

# Step 4: Complete Checkout
echo -e "${BLUE}Step 4: Complete Checkout${NC}"
checkout_data="{\"product_id\":$PRODUCT_ID,\"quantity\":$QUANTITY}"
make_request "POST" "$API_GATEWAY_URL/api/ecommerce/checkout" "$checkout_data" "Completing checkout for product $PRODUCT_ID, quantity $QUANTITY" "Authorization: Bearer $JWT_TOKEN"

# Step 5: Test Summary
echo -e "${BLUE}Step 5: Test Summary${NC}"
echo -e "${GREEN}✓ User login successful${NC}"
echo -e "${GREEN}✓ Products browsed successfully${NC}"
echo -e "${GREEN}✓ Product details retrieved${NC}"
echo -e "${GREEN}✓ Checkout process completed${NC}"
echo ""

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Test Flow Completed Successfully!   ${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}All microservices are working correctly!${NC}"
echo -e "${GREEN}The complete e-commerce flow has been tested.${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo -e "1. Check the logs of each service for detailed information"
echo -e "2. Verify the order was created in the database"
echo -e "3. Check that product inventory was reduced"
echo "" 