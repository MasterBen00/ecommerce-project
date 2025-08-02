const winston = require("winston");
const LogstashTransport = require("winston-logstash").LogstashTransport;

// Create logger instance
const logger = winston.createLogger({
    level: process.env.LOG_LEVEL || "info",
    format: winston.format.combine(
        winston.format.timestamp(),
        winston.format.errors({ stack: true }),
        winston.format.json()
    ),
    defaultMeta: {
        service: "cart-service",
        environment: process.env.NODE_ENV || "development",
    },
    transports: [
        // Console transport for development
        new winston.transports.Console({
            format: winston.format.combine(
                winston.format.colorize(),
                winston.format.simple()
            ),
        }),
        // Single file transport for all log levels
        new winston.transports.File({
            filename: 'logs/cart-service.log',
            level: 'silly', // capture all log levels
            format: winston.format.combine(
                winston.format.timestamp(),
                winston.format.json()
            ),
        }),



        // // Logstash transport for production logging
        // new LogstashTransport({
        //     host: process.env.LOGSTASH_HOST || "localhost",
        //     port: process.env.LOGSTASH_PORT || 5000,
        //     node_name: "cart-service",
        //     meta: {
        //         service: "cart-service",
        //         environment: process.env.NODE_ENV || "development",
        //     },
        // }),
    ],
});

// Add error handling for Logstash transport
// logger.transports.forEach((transport) => {
//     if (transport instanceof LogstashTransport) {
//         transport.on("error", (error) => {
//             console.error("Logstash transport error:", error);
//         });
//
//         transport.on("connect", () => {
//             console.log("Connected to Logstash");
//         });
//     }
// });

// Create a stream object for Morgan HTTP logging
logger.stream = {
    write: (message) => {
        logger.info(message.trim());
    },
};

// Function to get logger with trace ID
logger.withTraceId = (traceId) => {
    return winston.createLogger({
        level: process.env.LOG_LEVEL || "info",
        format: winston.format.combine(
            winston.format.timestamp(),
            winston.format.errors({ stack: true }),
            winston.format.json()
        ),
        defaultMeta: {
            service: "cart-service",
            environment: process.env.NODE_ENV || "development",
            traceId: traceId,
        },
        transports: logger.transports,
    });
};

module.exports = logger;
