const axios = require('axios');

// Configuration
const API_GATEWAY_URL = 'http://localhost:8000';
const USER_SERVICE_URL = 'http://localhost:8081';

// Test data
const testUser = {
    username: 'admin',
    email: 'admin@example.com',
    password: 'adminpassword'
};

const testProduct = {
    product_id: 1,
    quantity: 2
};

async function loginUser() {
    try {
        console.log('🔐 Logging in user...');
        const response = await axios.post(`${USER_SERVICE_URL}/api/auth/signin`, {
            username: testUser.username,
            password: testUser.password
        });
        
        const token = response.data.accessToken;
        console.log('✅ Login successful');
        return token;
    } catch (error) {
        console.error('❌ Login failed:', error.response?.data || error.message);
        throw error;
    }
}

async function testNormalCheckout(token) {
    try {
        console.log('\n🛒 Testing NORMAL checkout (with payment)...');
        
        const response = await axios.post(
            `${API_GATEWAY_URL}/api/ecommerce/checkout`,
            testProduct,
            {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        console.log('✅ Normal checkout successful:');
        console.log(JSON.stringify(response.data, null, 2));
        return response.data;
    } catch (error) {
        console.error('❌ Normal checkout failed:', error.response?.data || error.message);
        throw error;
    }
}

async function testCheckoutWithoutPayment(token) {
    try {
        console.log('\n🚨 Testing checkout WITHOUT payment (ANOMALY SCENARIO)...');
        
        const response = await axios.post(
            `${API_GATEWAY_URL}/api/ecommerce/checkout-withoutpayment`,
            testProduct,
            {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        console.log('✅ Checkout without payment successful (ANOMALY):');
        console.log(JSON.stringify(response.data, null, 2));
        return response.data;
    } catch (error) {
        console.error('❌ Checkout without payment failed:', error.response?.data || error.message);
        throw error;
    }
}

async function runTests() {
    try {
        console.log('🚀 Starting checkout endpoint tests...\n');
        
        // Login to get token
        const token = await loginUser();
        
        // Test normal checkout
        await testNormalCheckout(token);
        
        // Test checkout without payment
        await testCheckoutWithoutPayment(token);
        
        console.log('\n🎉 All tests completed!');
        console.log('\n📝 Summary:');
        console.log('- Normal checkout: Processes payment and reduces inventory');
        console.log('- Checkout without payment: Skips payment but still marks order as PAID (ANOMALY)');
        
    } catch (error) {
        console.error('💥 Test execution failed:', error.message);
    }
}

// Run the tests
runTests(); 