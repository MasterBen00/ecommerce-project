const { createClient } = require("redis");

// Redis configuration
const redisConfig = {
    host: process.env.REDIS_HOST || "localhost",
    port: process.env.REDIS_PORT || 6379,
    password: process.env.REDIS_PASSWORD || null,
    db: process.env.REDIS_DB || 0,
    retry_strategy: (options) => {
        if (options.error && options.error.code === "ECONNREFUSED") {
            // End reconnecting on a specific error and flush all commands with a individual error
            return new Error("The server refused the connection");
        }
        if (options.total_retry_time > 1000 * 60 * 60) {
            // End reconnecting after a specific timeout and flush all commands with a individual error
            return new Error("Retry time exhausted");
        }
        if (options.attempt > 10) {
            // End reconnecting with built in error
            return undefined;
        }
        // Reconnect after
        return Math.min(options.attempt * 100, 3000);
    },
};

// Create Redis client
const redisClient = createClient(redisConfig);

// Handle Redis events
redisClient.on("connect", () => {
    console.log("Connected to Redis");
});

redisClient.on("error", (err) => {
    console.error("Redis Client Error:", err);
});

redisClient.on("ready", () => {
    console.log("Redis client is ready");
});

redisClient.on("end", () => {
    console.log("Redis client disconnected");
});

// Connect to Redis
redisClient.connect().catch(console.error);

module.exports = redisClient;
