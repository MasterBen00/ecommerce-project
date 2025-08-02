<p align="center"><a href="https://laravel.com" target="_blank"><img src="https://raw.githubusercontent.com/laravel/art/master/logo-lockup/5%20SVG/2%20CMYK/1%20Full%20Color/laravel-logolockup-cmyk-red.svg" width="400" alt="Laravel Logo"></a></p>

<p align="center">
<a href="https://github.com/laravel/framework/actions"><img src="https://github.com/laravel/framework/workflows/tests/badge.svg" alt="Build Status"></a>
<a href="https://packagist.org/packages/laravel/framework"><img src="https://img.shields.io/packagist/dt/laravel/framework" alt="Total Downloads"></a>
<a href="https://packagist.org/packages/laravel/framework"><img src="https://img.shields.io/packagist/v/laravel/framework" alt="Latest Stable Version"></a>
<a href="https://packagist.org/packages/laravel/framework"><img src="https://img.shields.io/packagist/l/laravel/framework" alt="License"></a>
</p>

## About Laravel

Laravel is a web application framework with expressive, elegant syntax. We believe development must be an enjoyable and creative experience to be truly fulfilling. Laravel takes the pain out of development by easing common tasks used in many web projects, such as:

-   [Simple, fast routing engine](https://laravel.com/docs/routing).
-   [Powerful dependency injection container](https://laravel.com/docs/container).
-   Multiple back-ends for [session](https://laravel.com/docs/session) and [cache](https://laravel.com/docs/cache) storage.
-   Expressive, intuitive [database ORM](https://laravel.com/docs/eloquent).
-   Database agnostic [schema migrations](https://laravel.com/docs/migrations).
-   [Robust background job processing](https://laravel.com/docs/queues).
-   [Real-time event broadcasting](https://laravel.com/docs/broadcasting).

Laravel is accessible, powerful, and provides tools required for large, robust applications.

## Learning Laravel

Laravel has the most extensive and thorough [documentation](https://laravel.com/docs) and video tutorial library of all modern web application frameworks, making it a breeze to get started with the framework.

You may also try the [Laravel Bootcamp](https://bootcamp.laravel.com), where you will be guided through building a modern Laravel application from scratch.

If you don't feel like reading, [Laracasts](https://laracasts.com) can help. Laracasts contains thousands of video tutorials on a range of topics including Laravel, modern PHP, unit testing, and JavaScript. Boost your skills by digging into our comprehensive video library.

## Laravel Sponsors

We would like to extend our thanks to the following sponsors for funding Laravel development. If you are interested in becoming a sponsor, please visit the [Laravel Partners program](https://partners.laravel.com).

### Premium Partners

-   **[Vehikl](https://vehikl.com)**
-   **[Tighten Co.](https://tighten.co)**
-   **[Kirschbaum Development Group](https://kirschbaumdevelopment.com)**
-   **[64 Robots](https://64robots.com)**
-   **[Curotec](https://www.curotec.com/services/technologies/laravel)**
-   **[DevSquad](https://devsquad.com/hire-laravel-developers)**
-   **[Redberry](https://redberry.international/laravel-development)**
-   **[Active Logic](https://activelogic.com)**

## Contributing

Thank you for considering contributing to the Laravel framework! The contribution guide can be found in the [Laravel documentation](https://laravel.com/docs/contributions).

## Code of Conduct

In order to ensure that the Laravel community is welcoming to all, please review and abide by the [Code of Conduct](https://laravel.com/docs/contributions#code-of-conduct).

## Security Vulnerabilities

If you discover a security vulnerability within Laravel, please send an e-mail to Taylor Otwell via [taylor@laravel.com](mailto:taylor@laravel.com). All security vulnerabilities will be promptly addressed.

## License

The Laravel framework is open-sourced software licensed under the [MIT license](https://opensource.org/licenses/MIT).

# Payment Service

A comprehensive payment processing microservice built with Laravel 12, designed for e-commerce applications.

## Features

-   **Secure Payment Processing**: Handle payments with comprehensive validation and security measures
-   **Multiple Payment Methods**: Support for credit cards, bank transfers, and digital wallets
-   **Real-time Logging**: Integrated Logstash logging for all payment activities
-   **RESTful API**: Clean API endpoints for payment operations
-   **Transaction Tracking**: Complete payment lifecycle management
-   **Statistics & Analytics**: Payment statistics and reporting
-   **Modern UI**: Responsive payment form with real-time validation
-   **Comprehensive Testing**: Full test coverage for all payment operations

## Architecture

```
Payment Service
├── Controllers (PaymentController)
├── Models (Payment)
├── Services (PaymentService)
├── Views (Payment Forms & Results)
├── API Routes (/api/payments/*)
├── Database (Payments Table)
└── Logging (Logstash Integration)
```

## Installation

### Prerequisites

-   PHP 8.2+
-   Composer
-   MySQL 8.0+
-   Docker & Docker Compose (for containerized setup)

### Setup

1. **Clone the repository**

    ```bash
    git clone <repository-url>
    cd payment
    ```

2. **Install dependencies**

    ```bash
    composer install
    ```

3. **Environment setup**

    ```bash
    cp .env.example .env
    php artisan key:generate
    ```

4. **Configure database**

    ```env
    DB_CONNECTION=mysql
    DB_HOST=127.0.0.1
    DB_PORT=3306
    DB_DATABASE=payment_service
    DB_USERNAME=root
    DB_PASSWORD=password
    ```

5. **Run migrations**

    ```bash
    php artisan migrate
    ```

6. **Start the application**

    ```bash
    # Using Laravel Sail (recommended)
    ./vendor/bin/sail up -d

    # Or using PHP's built-in server
    php artisan serve
    ```

## API Documentation

### Payment Endpoints

#### Create Payment

```http
POST /api/payments
Content-Type: application/json

{
    "name": "John Doe",
    "email": "john@example.com",
    "amount": 100.50,
    "currency": "USD",
    "description": "Order #12345",
    "payment_method": "card"
}
```

**Response:**

```json
{
    "success": true,
    "message": "Payment created successfully",
    "data": {
        "transaction_id": "TXN_ABC123_1234567890",
        "amount": "100.50",
        "currency": "USD",
        "status": "pending"
    }
}
```

#### Process Payment

```http
POST /api/payments/process
Content-Type: application/json

{
    "transaction_id": "TXN_ABC123_1234567890"
}
```

#### Get Payment Status

```http
GET /api/payments/status?transaction_id=TXN_ABC123_1234567890
```

#### Payment Callback

```http
POST /api/payments/callback
Content-Type: application/json

{
    "transaction_id": "TXN_ABC123_1234567890",
    "status": "success",
    "gateway_response": "Payment approved"
}
```

#### Get Statistics

```http
GET /api/payments/stats
```

### Web Routes

-   `GET /payment` - Payment form
-   `GET /payment/success` - Success page
-   `GET /payment/failed` - Failed page

## Database Schema

### Payments Table

| Column           | Type          | Description                   |
| ---------------- | ------------- | ----------------------------- |
| id               | bigint        | Primary key                   |
| transaction_id   | string        | Unique transaction identifier |
| user_id          | bigint        | Associated user (nullable)    |
| customer_name    | string        | Customer's full name          |
| customer_email   | string        | Customer's email              |
| amount           | decimal(10,2) | Payment amount                |
| currency         | string(3)     | Currency code                 |
| payment_method   | string        | Payment method used           |
| status           | string        | Payment status                |
| description      | text          | Payment description           |
| metadata         | json          | Additional payment data       |
| processed_at     | timestamp     | Processing timestamp          |
| gateway_response | string        | Gateway response              |
| created_at       | timestamp     | Creation timestamp            |
| updated_at       | timestamp     | Last update timestamp         |

## Payment Statuses

-   `pending` - Payment created, awaiting processing
-   `processing` - Payment being processed
-   `completed` - Payment successful
-   `failed` - Payment failed
-   `cancelled` - Payment cancelled

## Logging

The service uses Logstash for centralized logging. All payment activities are logged with structured data:

### Log Levels

-   **INFO**: Payment creation, successful processing
-   **WARNING**: Validation failures, retry attempts
-   **ERROR**: Processing failures, system errors

### Log Structure

```json
{
    "level": "info",
    "message": "Payment created successfully",
    "transaction_id": "TXN_ABC123_1234567890",
    "customer_email": "john@example.com",
    "amount": 100.5,
    "currency": "USD",
    "timestamp": "2024-01-01T12:00:00Z"
}
```

## Testing

Run the test suite:

```bash
# Run all tests
php artisan test

# Run specific test file
php artisan test tests/Feature/PaymentTest.php

# Run with coverage
php artisan test --coverage
```

### Test Coverage

-   Payment creation and validation
-   Payment processing
-   Callback handling
-   Status retrieval
-   Statistics
-   Error handling
-   Edge cases

## Docker Setup

The application includes Docker configuration for easy deployment:

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Services

-   **Laravel App**: Main application
-   **MySQL**: Database
-   **Logstash**: Log aggregation

## Security Features

-   CSRF protection on all forms
-   Input validation and sanitization
-   SQL injection prevention
-   XSS protection
-   Rate limiting (configurable)
-   Secure transaction ID generation
-   Audit logging

## Configuration

### Environment Variables

```env
# Database
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=payment_service
DB_USERNAME=root
DB_PASSWORD=password

# Logging
LOG_CHANNEL=stack
LOG_STACK=single,logstash
LOGSTASH_HOST=127.0.0.1
LOGSTASH_PORT=5044

# Application
APP_NAME="Payment Service"
APP_ENV=local
APP_DEBUG=true
APP_URL=http://localhost
```

## Development

### Code Style

The project uses Laravel Pint for code styling:

```bash
# Format code
./vendor/bin/pint

# Check code style
./vendor/bin/pint --test
```

### Database Seeding

```bash
# Seed with test data
php artisan db:seed

# Create specific payment records
php artisan tinker
>>> App\Models\Payment::factory()->count(10)->create();
```

## Deployment

### Production Checklist

-   [ ] Set `APP_ENV=production`
-   [ ] Set `APP_DEBUG=false`
-   [ ] Configure production database
-   [ ] Set up SSL certificates
-   [ ] Configure Logstash for production
-   [ ] Set up monitoring and alerting
-   [ ] Configure backup strategy
-   [ ] Set up CI/CD pipeline

### Performance Optimization

-   Enable Redis caching
-   Configure database indexes
-   Set up CDN for static assets
-   Enable HTTP/2
-   Configure proper PHP-FPM settings

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions:

-   Create an issue in the repository
-   Contact the development team
-   Check the documentation

---

**Note**: This is a demo payment service. For production use, integrate with real payment gateways like Stripe, PayPal, or other payment processors.
