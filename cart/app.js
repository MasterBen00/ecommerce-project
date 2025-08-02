var express = require('express');
var path = require('path');
var cookieParser = require('cookie-parser');
var logger = require('morgan');
var cors = require('cors');
var bodyParser = require('body-parser');

// Import custom logger
var customLogger = require('./utils/logger');

// Import trace ID middleware
var traceIdMiddleware = require('./middleware/traceId');

var indexRouter = require('./routes/index');
var usersRouter = require('./routes/users');
var cartRouter = require('./routes/cart');

var app = express();

// Configure CORS
app.use(cors({
  origin: process.env.ALLOWED_ORIGINS ? process.env.ALLOWED_ORIGINS.split(',') : '*',
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization']
}));

// Configure body parser
app.use(bodyParser.json({ limit: '10mb' }));
app.use(bodyParser.urlencoded({ extended: true, limit: '10mb' }));

// Configure Morgan HTTP logging with custom logger
app.use(logger('combined', { stream: customLogger.stream }));

// Add trace ID middleware early in the pipeline
app.use(traceIdMiddleware);

// Parse JSON and URL-encoded bodies
app.use(express.json());
app.use(express.urlencoded({ extended: false }));
app.use(cookieParser());
app.use(express.static(path.join(__dirname, 'public')));

// Routes
app.use('/', indexRouter);
app.use('/users', usersRouter);
app.use('/api/cart', cartRouter);

// Health check endpoint
app.get('/health', (req, res) => {
  const loggerWithTrace = customLogger.withTraceId(req.traceId);
  loggerWithTrace.info('Health check requested');
  res.json({ 
    status: 'OK', 
    service: 'cart-service',
    timestamp: new Date().toISOString()
  });
});

// 404 handler
app.use((req, res, next) => {
  const loggerWithTrace = customLogger.withTraceId(req.traceId);
  loggerWithTrace.warn('Route not found', { 
    method: req.method, 
    url: req.url 
  });
  res.status(404).json({ error: 'Route not found' });
});

// Error handler
app.use((err, req, res, next) => {
  const loggerWithTrace = customLogger.withTraceId(req.traceId);
  loggerWithTrace.error('Unhandled error', { 
    error: err.message, 
    stack: err.stack,
    method: req.method,
    url: req.url
  });
  
  res.status(err.status || 500).json({ 
    error: process.env.NODE_ENV === 'production' ? 'Internal server error' : err.message 
  });
});

module.exports = app;
