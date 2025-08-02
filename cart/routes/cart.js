const express = require("express");
const router = express.Router();
const cartService = require("../services/cartService");
const logger = require("../utils/logger");

// Middleware to validate cart ID
const validateCartId = (req, res, next) => {
    const { cartId } = req.params;
    if (!cartId) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.warn("Cart ID is required", { path: req.path });
        return res.status(400).json({ error: "Cart ID is required" });
    }
    next();
};

// Middleware to validate product data
const validateProductData = (req, res, next) => {
    const { id, name, price } = req.body;
    if (!id || !name || !price) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.warn("Invalid product data", {
            path: req.path,
            body: req.body,
        });
        return res.status(400).json({
            error: "Product must have id, name, and price",
        });
    }

    if (typeof price !== "number" || price <= 0) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.warn("Invalid product price", {
            path: req.path,
            price,
        });
        return res.status(400).json({
            error: "Price must be a positive number",
        });
    }

    next();
};

// GET /api/cart/:cartId - Get cart by ID
router.get("/:cartId", validateCartId, async (req, res) => {
    try {
        const { cartId } = req.params;
        const cart = await cartService.getCart(cartId);

        if (!cart) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn("Cart not found", { cartId });
            return res.status(404).json({ error: "Cart not found" });
        }

        const total = await cartService.getCartTotal(cartId);
        const response = {
            ...cart,
            total: total,
        };

        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("Cart retrieved successfully", { cartId });
        res.json(response);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error retrieving cart", {
            cartId: req.params.cartId,
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

// GET /api/cart/user/:userId - Get cart by user ID
router.get("/user/:userId", async (req, res) => {
    try {
        const { userId } = req.params;
        const cart = await cartService.getCartByUserId(userId);

        if (!cart) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn("No cart found for user", { userId });
            return res.status(404).json({ error: "No cart found for user" });
        }

        const total = await cartService.getCartTotal(cart.id);
        const response = {
            ...cart,
            total: total,
        };

        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("User cart retrieved successfully", {
            userId,
            cartId: cart.id,
        });
        res.json(response);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error retrieving user cart", {
            userId: req.params.userId,
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

// POST /api/cart - Create a new cart
router.post("/", async (req, res) => {
    try {
        const { userId } = req.body;

        if (!userId) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn("User ID is required for cart creation", {
                body: req.body,
            });
            return res.status(400).json({ error: "User ID is required" });
        }

        const cart = await cartService.createCart(userId);
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("Cart created successfully", {
            cartId: cart.id,
            userId,
        });
        res.status(201).json(cart);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error creating cart", {
            body: req.body,
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

// POST /api/cart/:cartId/products - Add product to cart
router.post(
    "/:cartId/products",
    validateCartId,
    validateProductData,
    async (req, res) => {
        try {
            const { cartId } = req.params;
            const product = req.body;

            const updatedCart = await cartService.addProduct(cartId, product);

            if (!updatedCart) {
                const loggerWithTrace = logger.withTraceId(req.traceId);
                loggerWithTrace.warn("Cart not found for adding product", {
                    cartId,
                });
                return res.status(404).json({ error: "Cart not found" });
            }

            const total = await cartService.getCartTotal(cartId);
            const response = {
                ...updatedCart,
                total: total,
            };

            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.info("Product added to cart successfully", {
                cartId,
                productId: product.id,
            });
            res.json(response);
        } catch (error) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.error("Error adding product to cart", {
                cartId: req.params.cartId,
                product: req.body,
                error: error.message,
            });
            res.status(500).json({ error: "Internal server error" });
        }
    }
);

// PUT /api/cart/:cartId/products/:productId - Update product quantity
router.put("/:cartId/products/:productId", validateCartId, async (req, res) => {
    try {
        const { cartId, productId } = req.params;
        const { quantity } = req.body;

        if (!quantity || typeof quantity !== "number" || quantity < 0) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn("Invalid quantity provided", {
                cartId,
                productId,
                quantity,
            });
            return res
                .status(400)
                .json({ error: "Valid quantity is required" });
        }

        const updatedCart = await cartService.updateProductQuantity(
            cartId,
            productId,
            quantity
        );

        if (!updatedCart) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn(
                "Cart or product not found for quantity update",
                {
                    cartId,
                    productId,
                }
            );
            return res.status(404).json({ error: "Cart or product not found" });
        }

        const total = await cartService.getCartTotal(cartId);
        const response = {
            ...updatedCart,
            total: total,
        };

        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("Product quantity updated successfully", {
            cartId,
            productId,
            quantity,
        });
        res.json(response);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error updating product quantity", {
            cartId: req.params.cartId,
            productId: req.params.productId,
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

// DELETE /api/cart/:cartId/products/:productId - Remove product from cart
router.delete(
    "/:cartId/products/:productId",
    validateCartId,
    async (req, res) => {
        try {
            const { cartId, productId } = req.params;

            const updatedCart = await cartService.removeProduct(
                cartId,
                productId
            );

            if (!updatedCart) {
                const loggerWithTrace = logger.withTraceId(req.traceId);
                loggerWithTrace.warn("Cart not found for removing product", {
                    cartId,
                });
                return res.status(404).json({ error: "Cart not found" });
            }

            const total = await cartService.getCartTotal(cartId);
            const response = {
                ...updatedCart,
                total: total,
            };

            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.info("Product removed from cart successfully", {
                cartId,
                productId,
            });
            res.json(response);
        } catch (error) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.error("Error removing product from cart", {
                cartId: req.params.cartId,
                productId: req.params.productId,
                error: error.message,
            });
            res.status(500).json({ error: "Internal server error" });
        }
    }
);

// DELETE /api/cart/:cartId - Clear cart
router.delete("/:cartId", validateCartId, async (req, res) => {
    try {
        const { cartId } = req.params;

        const updatedCart = await cartService.clearCart(cartId);

        if (!updatedCart) {
            const loggerWithTrace = logger.withTraceId(req.traceId);
            loggerWithTrace.warn("Cart not found for clearing", { cartId });
            return res.status(404).json({ error: "Cart not found" });
        }

        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("Cart cleared successfully", { cartId });
        res.json(updatedCart);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error clearing cart", {
            cartId: req.params.cartId,
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

// GET /api/cart - Get all carts (for debugging/admin purposes)
router.get("/", async (req, res) => {
    try {
        const carts = await cartService.getAllCarts();
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.info("All carts retrieved", { count: carts.length });
        res.json(carts);
    } catch (error) {
        const loggerWithTrace = logger.withTraceId(req.traceId);
        loggerWithTrace.error("Error retrieving all carts", {
            error: error.message,
        });
        res.status(500).json({ error: "Internal server error" });
    }
});

module.exports = router;
