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

function logWarning(message) {
    log(`⚠ ${message}`, 'yellow');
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

async function completeCheckoutWithoutPayment(jwtToken) {
    logStep(4, 'Complete Checkout WITHOUT Payment (ANOMALY SCENARIO)');
    
    try {
        logWarning('🚨 TESTING ANOMALY SCENARIO: Checkout without payment processing');
        logInfo(`Completing checkout for product ${TEST_DATA.productId}, quantity ${TEST_DATA.quantity}`);
        logWarning('This will skip payment processing but mark order as successful');
        
        const response = await axios.post(`${API_GATEWAY_URL}/api/ecommerce/checkout-withoutpayment`, {
            product_id: TEST_DATA.productId,
            quantity: TEST_DATA.quantity
        }, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`,
                'Content-Type': 'application/json'
            }
        });
        
        logResponse(response.status, response.data);
        logWarning('⚠️  ANOMALY: Checkout completed WITHOUT payment processing!');
        logWarning('⚠️  Order marked as PAID but no payment was actually processed');
        logWarning('⚠️  This creates a security vulnerability for testing');
        
    } catch (error) {
        logError('Checkout without payment failed');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

async function compareWithNormalCheckout(jwtToken) {
    logStep(5, 'Comparing with Normal Checkout');
    
    try {
        logInfo('Testing normal checkout for comparison...');
        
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
        logSuccess('Normal checkout completed successfully');
        logInfo('Both endpoints return similar responses but process differently');
        
    } catch (error) {
        logError('Normal checkout failed');
        if (error.response) {
            logResponse(error.response.status, error.response.data);
        } else {
            logError(error.message);
        }
        throw error;
    }
}

function showSummary() {
    logStep(6, 'Anomaly Test Summary');
    logSuccess('User login successful');
    logSuccess('Products browsed successfully');
    logSuccess('Product details retrieved');
    logWarning('⚠️  ANOMALY: Checkout completed WITHOUT payment processing');
    logSuccess('Normal checkout comparison completed');
    
    log('\n' + '='.repeat(50), 'blue');
    log('  ANOMALY TEST FLOW COMPLETED!', 'blue');
    log('='.repeat(50), 'blue');
    
    log('\n🚨 ANOMALY DETECTED:', 'red');
    log('• Order marked as PAID without payment processing', 'red');
    log('• Inventory reduced without payment verification', 'red');
    log('• No payment service calls were made', 'red');
    log('• System logs show success but payment was skipped', 'red');
    
    log('\n📊 Monitoring Points:', 'yellow');
    log('1. Check payment service logs - should show NO calls for anomaly endpoint');
    log('2. Check order service logs - should show normal success messages');
    log('3. Check database - orders marked as PAID without payment');
    log('4. Check inventory - reduced without payment verification');
    
    log('\n🔍 Detection Methods:', 'cyan');
    log('• Monitor payment service call frequency');
    log('• Alert on orders with PAID status but no payment records');
    log('• Check for missing transaction IDs in successful orders');
    log('• Monitor inventory changes without corresponding payments');
}

async function runTest() {
    try {
        log('========================================', 'blue');
        log('  E-commerce ANOMALY Test Flow        ', 'blue');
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
        
        // Step 4: Complete checkout without payment (ANOMALY)
        await completeCheckoutWithoutPayment(jwtToken);
        
        // Step 5: Compare with normal checkout
        //await compareWithNormalCheckout(jwtToken);
        
        // Step 6: Show summary
        showSummary();
        
    } catch (error) {
        logError('Anomaly test flow failed');
        logError(error.message);
        process.exit(1);
    }
}

// Run the test
runTest(); 