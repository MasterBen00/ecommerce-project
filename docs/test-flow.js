#!/usr/bin/env node

const axios = require('axios');

// Configuration
const API_GATEWAY_URL = 'http://localhost:8000';
const TEST_DATA = {
    username: 'admin',
    password: 'adminpassword',
    productId: 1,
    quantity: 2
};

// Colors for console output
const colors = {
    reset: '\x1b[0m',
    red: '\x1b[31m',
    green: '\x1b[32m',
    yellow: '\x1b[33m',
    blue: '\x1b[34m',
    magenta: '\x1b[35m',
    cyan: '\x1b[36m'
};

function log(message, color = 'reset') {
    console.log(`${colors[color]}${message}${colors.reset}`);
}

function logStep(stepNumber, description) {
    log(`\n${colors.blue}Step ${stepNumber}: ${description}${colors.reset}`);
    log(`${colors.blue}${'='.repeat(50)}${colors.reset}`);
}

function logSuccess(message) {
    log(`✓ ${message}`, 'green');
}

function logError(message) {
    log(`✗ ${message}`, 'red');
}

function logInfo(message) {
    log(`ℹ ${message}`, 'cyan');
}

function logResponse(statusCode, data) {
    log(`Status Code: ${statusCode}`, 'yellow');
    log('Response:', 'yellow');
    console.log(JSON.stringify(data, null, 2));
}

async function checkServiceHealth() {
    logStep(0, 'Checking Services');
    
    try {
        logInfo('Checking if API Gateway is running...');
        const response = await axios.get(`${API_GATEWAY_URL}/health`);
        logSuccess('API Gateway is running');
        return true;
    } catch (error) {
        logError('API Gateway is not running');
        logError('Please start the API Gateway first');
        return false;
    }
}

async function login() {
    logStep(1, 'Login and Get JWT Token');
    
    try {
        logInfo(`Logging in user: ${TEST_DATA.username}`);
        
        const response = await axios.post(`${API_GATEWAY_URL}/login`, {
            usernameOrEmail: TEST_DATA.username,
            password: TEST_DATA.password
        });
        
        logResponse(response.status, response.data);
        
        // Extract JWT token (assuming it's a string response)
        const jwtToken = response.data;
        
        if (!jwtToken) {
            throw new Error('No JWT token received');
        }
        
        logSuccess('JWT Token extracted successfully');
        return jwtToken;
        
    } catch (error) {
        logError('Login failed');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

async function browseProducts(jwtToken) {
    logStep(2, 'Browsing Products');
    
    try {
        logInfo('Getting list of products');
        
        const response = await axios.get(`${API_GATEWAY_URL}/api/ecommerce/products`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        });
        
        logResponse(response.status, response.data);
        logSuccess('Products retrieved successfully');
        
    } catch (error) {
        logError('Failed to browse products');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

async function getProductDetails(jwtToken) {
    logStep(3, 'Getting Product Details');
    
    try {
        logInfo(`Getting details for product ID: ${TEST_DATA.productId}`);
        
        const response = await axios.get(`${API_GATEWAY_URL}/api/ecommerce/products/${TEST_DATA.productId}`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        });
        
        logResponse(response.status, response.data);
        logSuccess('Product details retrieved successfully');
        
    } catch (error) {
        logError('Failed to get product details');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

async function completeCheckout(jwtToken) {
    logStep(4, 'Complete Checkout');
    
    try {
        logInfo(`Completing checkout for product ${TEST_DATA.productId}, quantity ${TEST_DATA.quantity}`);
        
        const response = await axios.post(`${API_GATEWAY_URL}/api/ecommerce/checkout`, {
            product_id: TEST_DATA.productId,
            quantity: TEST_DATA.quantity
        }, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`,
                'Content-Type': 'application/json'
            }
        });
        
        logResponse(response.status, response.data);
        logSuccess('Checkout completed successfully');
        
    } catch (error) {
        logError('Checkout failed');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

function showSummary() {
    logStep(5, 'Test Summary');
    logSuccess('User login successful');
    logSuccess('Products browsed successfully');
    logSuccess('Product details retrieved');
    logSuccess('Checkout process completed');
    
    log('\n' + '='.repeat(50), 'blue');
    log('  Test Flow Completed Successfully!', 'blue');
    log('='.repeat(50), 'blue');
    
    log('\nAll microservices are working correctly!', 'green');
    log('The complete e-commerce flow has been tested.', 'green');
    
    log('\nNext steps:', 'yellow');
    log('1. Check the logs of each service for detailed information');
    log('2. Verify the order was created in the database');
    log('3. Check that product inventory was reduced');
}

async function runTest() {
    try {
        log('========================================', 'blue');
        log('  E-commerce Microservices Test Flow   ', 'blue');
        log('========================================', 'blue');
        
        // Step 0: Check service health
        const isHealthy = await checkServiceHealth();
        if (!isHealthy) {
            process.exit(1);
        }
        
        // Step 1: Login
        const jwtToken = await login();
        
        // Step 2: Browse products
        await browseProducts(jwtToken);
        
        // Step 3: Get product details
        await getProductDetails(jwtToken);
        
        // Step 4: Complete checkout
        await completeCheckout(jwtToken);
        
        // Step 5: Show summary
        showSummary();
        
    } catch (error) {
        logError('Test flow failed');
        logError(error.message);
        process.exit(1);
    }
}

// Run the test
runTest(); 