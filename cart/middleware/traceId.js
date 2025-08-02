const { v4: uuidv4 } = require("uuid");

/**
 * Middleware to handle request trace ID
 * If a trace ID is already present in headers, use it; otherwise generate a new one
 */
const traceIdMiddleware = (req, res, next) => {
    // Check for existing trace ID in headers
    const existingTraceId =
        req.headers["x-trace-id"] ||
        req.headers["X-Trace-Id"] ||
        req.headers["x-request-id"] ||
        req.headers["trace-id"];

    // Generate new trace ID if none exists
    const traceId = existingTraceId || uuidv4();

    // Set trace ID in request object for use throughout the request lifecycle
    req.traceId = traceId;

    // Add trace ID to response headers
    res.setHeader("X-Trace-ID", traceId);

    // Add trace ID to request headers for downstream services
    req.headers["x-trace-id"] = traceId;
    req.headers["X-Trace-Id"] = traceId;

    next();
};

module.exports = traceIdMiddleware;
