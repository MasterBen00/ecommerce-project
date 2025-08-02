const { v4: uuidv4 } = require("uuid");
const redis = require("../config/redis");

class CartService {
    constructor() {
        this.logger = require("../utils/logger");
        this.CART_PREFIX = "cart:";
        this.USER_CART_PREFIX = "user_cart:";
    }

    // Create a new cart for a user
    async createCart(userId) {
        const cartId = uuidv4();
        const cart = {
            id: cartId,
            userId: userId,
            items: [],
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
        };

        try {
            // Store cart data in Redis
            await redis.set(
                `${this.CART_PREFIX}${cartId}`,
                JSON.stringify(cart),
                "EX",
                86400 // Expire after 24 hours
            );

            // Store user-cart mapping
            await redis.set(
                `${this.USER_CART_PREFIX}${userId}`,
                cartId,
                "EX",
                86400 // Expire after 24 hours
            );

            this.logger.info("Cart created", { cartId, userId });
            return cart;
        } catch (error) {
            this.logger.error("Error creating cart", {
                cartId,
                userId,
                error: error.message,
            });
            throw error;
        }
    }

    // Get cart by ID
    async getCart(cartId) {
        try {
            const cartData = await redis.get(`${this.CART_PREFIX}${cartId}`);
            if (!cartData) {
                this.logger.warn("Cart not found", { cartId });
                return null;
            }

            const cart = JSON.parse(cartData);
            this.logger.info("Cart retrieved", { cartId });
            return cart;
        } catch (error) {
            this.logger.error("Error retrieving cart", {
                cartId,
                error: error.message,
            });
            throw error;
        }
    }

    // Get cart by user ID
    async getCartByUserId(userId) {
        try {
            const cartId = await redis.get(`${this.USER_CART_PREFIX}${userId}`);
            if (!cartId) {
                this.logger.warn("No cart found for user", { userId });
                return null;
            }

            const cart = await this.getCart(cartId);
            if (cart) {
                this.logger.info("Cart found for user", { cartId, userId });
            }
            return cart;
        } catch (error) {
            this.logger.error("Error retrieving cart by user ID", {
                userId,
                error: error.message,
            });
            throw error;
        }
    }

    // Add product to cart
    async addProduct(cartId, product) {
        try {
            const cart = await this.getCart(cartId);
            if (!cart) {
                this.logger.warn("Cart not found for adding product", {
                    cartId,
                });
                return null;
            }

            // Validate product data
            if (!product.id || !product.name || !product.price) {
                this.logger.error("Invalid product data", { cartId, product });
                throw new Error(
                    "Invalid product data. Product must have id, name, and price."
                );
            }

            // Check if product already exists in cart
            const existingItemIndex = cart.items.findIndex(
                (item) => item.id === product.id
            );

            if (existingItemIndex !== -1) {
                // Update quantity if product already exists
                cart.items[existingItemIndex].quantity += product.quantity || 1;
                this.logger.info("Product quantity updated in cart", {
                    cartId,
                    productId: product.id,
                    newQuantity: cart.items[existingItemIndex].quantity,
                });
            } else {
                // Add new product to cart
                cart.items.push({
                    id: product.id,
                    name: product.name,
                    price: product.price,
                    quantity: product.quantity || 1,
                    addedAt: new Date().toISOString(),
                });
                this.logger.info("Product added to cart", {
                    cartId,
                    productId: product.id,
                });
            }

            cart.updatedAt = new Date().toISOString();
            await redis.set(
                `${this.CART_PREFIX}${cartId}`,
                JSON.stringify(cart),
                "EX",
                86400 // Expire after 24 hours
            );

            return cart;
        } catch (error) {
            this.logger.error("Error adding product to cart", {
                cartId,
                productId: product?.id,
                error: error.message,
            });
            throw error;
        }
    }

    // Remove product from cart
    async removeProduct(cartId, productId) {
        try {
            const cart = await this.getCart(cartId);
            if (!cart) {
                this.logger.warn("Cart not found for removing product", {
                    cartId,
                });
                return null;
            }

            const initialLength = cart.items.length;
            cart.items = cart.items.filter((item) => item.id !== productId);

            if (cart.items.length < initialLength) {
                cart.updatedAt = new Date().toISOString();
                await redis.set(
                    `${this.CART_PREFIX}${cartId}`,
                    JSON.stringify(cart),
                    "EX",
                    86400 // Expire after 24 hours
                );
                this.logger.info("Product removed from cart", {
                    cartId,
                    productId,
                });
            } else {
                this.logger.warn("Product not found in cart for removal", {
                    cartId,
                    productId,
                });
            }

            return cart;
        } catch (error) {
            this.logger.error("Error removing product from cart", {
                cartId,
                productId,
                error: error.message,
            });
            throw error;
        }
    }

    // Update product quantity
    async updateProductQuantity(cartId, productId, quantity) {
        try {
            const cart = await this.getCart(cartId);
            if (!cart) {
                this.logger.warn(
                    "Cart not found for updating product quantity",
                    {
                        cartId,
                    }
                );
                return null;
            }

            const item = cart.items.find((item) => item.id === productId);
            if (!item) {
                this.logger.warn(
                    "Product not found in cart for quantity update",
                    {
                        cartId,
                        productId,
                    }
                );
                return null;
            }

            if (quantity <= 0) {
                return await this.removeProduct(cartId, productId);
            }

            item.quantity = quantity;
            cart.updatedAt = new Date().toISOString();
            await redis.set(
                `${this.CART_PREFIX}${cartId}`,
                JSON.stringify(cart),
                "EX",
                86400 // Expire after 24 hours
            );

            this.logger.info("Product quantity updated", {
                cartId,
                productId,
                newQuantity: quantity,
            });
            return cart;
        } catch (error) {
            this.logger.error("Error updating product quantity", {
                cartId,
                productId,
                quantity,
                error: error.message,
            });
            throw error;
        }
    }

    // Clear cart
    async clearCart(cartId) {
        try {
            const cart = await this.getCart(cartId);
            if (!cart) {
                this.logger.warn("Cart not found for clearing", { cartId });
                return null;
            }

            cart.items = [];
            cart.updatedAt = new Date().toISOString();
            await redis.set(
                `${this.CART_PREFIX}${cartId}`,
                JSON.stringify(cart),
                "EX",
                86400 // Expire after 24 hours
            );

            this.logger.info("Cart cleared", { cartId });
            return cart;
        } catch (error) {
            this.logger.error("Error clearing cart", {
                cartId,
                error: error.message,
            });
            throw error;
        }
    }

    // Get cart total
    async getCartTotal(cartId) {
        try {
            const cart = await this.getCart(cartId);
            if (!cart) {
                return 0;
            }

            return cart.items.reduce((total, item) => {
                return total + item.price * item.quantity;
            }, 0);
        } catch (error) {
            this.logger.error("Error calculating cart total", {
                cartId,
                error: error.message,
            });
            return 0;
        }
    }

    // Get all carts (for debugging/admin purposes)
    async getAllCarts() {
        try {
            const keys = await redis.keys(`${this.CART_PREFIX}*`);
            const carts = [];

            for (const key of keys) {
                const cartData = await redis.get(key);
                if (cartData) {
                    carts.push(JSON.parse(cartData));
                }
            }

            return carts;
        } catch (error) {
            this.logger.error("Error retrieving all carts", {
                error: error.message,
            });
            return [];
        }
    }
}

module.exports = new CartService();
