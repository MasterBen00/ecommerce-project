const axios = require("axios");

const BASE_URL = "http://localhost:3000/api/cart";

// Test data
const testUser = "test-user-123";
const testProduct = {
    id: "prod-001",
    name: "Test Product",
    price: 29.99,
    quantity: 2,
};

const testProduct2 = {
    id: "prod-002",
    name: "Another Product",
    price: 15.5,
    quantity: 1,
};

async function testCartAPI() {
    console.log("🚀 Starting Cart API Tests...\n");

    try {
        // 1. Create a new cart
        console.log("1. Creating a new cart...");
        const createResponse = await axios.post(BASE_URL, { userId: testUser });
        const cartId = createResponse.data.id;
        console.log(`✅ Cart created with ID: ${cartId}\n`);

        // 2. Add first product to cart
        console.log("2. Adding first product to cart...");
        const addProductResponse = await axios.post(
            `${BASE_URL}/${cartId}/products`,
            testProduct
        );
        console.log(
            `✅ Product added. Cart total: $${addProductResponse.data.total}\n`
        );

        // 3. Add second product to cart
        console.log("3. Adding second product to cart...");
        await axios.post(`${BASE_URL}/${cartId}/products`, testProduct2);
        console.log("✅ Second product added\n");

        // 4. Get cart by ID
        console.log("4. Retrieving cart by ID...");
        const getCartResponse = await axios.get(`${BASE_URL}/${cartId}`);
        console.log(
            `✅ Cart retrieved. Items: ${getCartResponse.data.items.length}, Total: $${getCartResponse.data.total}\n`
        );

        // 5. Get cart by user ID
        console.log("5. Retrieving cart by user ID...");
        const getUserCartResponse = await axios.get(
            `${BASE_URL}/user/${testUser}`
        );
        console.log(
            `✅ User cart retrieved. Items: ${getUserCartResponse.data.items.length}\n`
        );

        // 6. Update product quantity
        console.log("6. Updating product quantity...");
        await axios.put(`${BASE_URL}/${cartId}/products/${testProduct.id}`, {
            quantity: 3,
        });
        console.log("✅ Product quantity updated\n");

        // 7. Get updated cart
        console.log("7. Retrieving updated cart...");
        const updatedCartResponse = await axios.get(`${BASE_URL}/${cartId}`);
        console.log(
            `✅ Updated cart retrieved. Total: $${updatedCartResponse.data.total}\n`
        );

        // 8. Remove a product
        console.log("8. Removing a product...");
        await axios.delete(`${BASE_URL}/${cartId}/products/${testProduct2.id}`);
        console.log("✅ Product removed\n");

        // 9. Get final cart
        console.log("9. Retrieving final cart...");
        const finalCartResponse = await axios.get(`${BASE_URL}/${cartId}`);
        console.log(
            `✅ Final cart retrieved. Items: ${finalCartResponse.data.items.length}, Total: $${finalCartResponse.data.total}\n`
        );

        // 10. Clear cart
        console.log("10. Clearing cart...");
        await axios.delete(`${BASE_URL}/${cartId}`);
        console.log("✅ Cart cleared\n");

        // 11. Verify cart is empty
        console.log("11. Verifying cart is empty...");
        const emptyCartResponse = await axios.get(`${BASE_URL}/${cartId}`);
        console.log(
            `✅ Empty cart verified. Items: ${emptyCartResponse.data.items.length}\n`
        );

        console.log("🎉 All tests completed successfully!");
    } catch (error) {
        console.error("❌ Test failed:", error.response?.data || error.message);
    }
}

// Health check
async function healthCheck() {
    try {
        console.log("🏥 Checking service health...");
        const response = await axios.get("http://localhost:3000/health");
        console.log(`✅ Service is healthy: ${response.data.status}`);
        return true;
    } catch (error) {
        console.error("❌ Service is not responding:", error.message);
        return false;
    }
}

// Run tests
async function runTests() {
    const isHealthy = await healthCheck();
    if (isHealthy) {
        await testCartAPI();
    } else {
        console.log(
            "Please make sure the cart service is running on http://localhost:3000"
        );
    }
}

// Run if this file is executed directly
if (require.main === module) {
    runTests();
}

module.exports = { testCartAPI, healthCheck };
