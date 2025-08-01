# Inventory Service

A microservice for managing inventory items with support for CRUD operations, quantity adjustments, optimistic locking for concurrent modifications, and distributed tracing capabilities.

## Features

- Create, Read, Update, and Delete inventory items
- Increase/Decrease inventory quantities
- Pagination and sorting support
- Optimistic locking for concurrent modifications
- Validation for all inputs
- Comprehensive error handling
- RESTful API design
- Distributed tracing with unique trace IDs
- Automatic trace ID generation and propagation

## Technology Stack

- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database (for staging)
- Gradle
- JUnit 5 for testing

## Prerequisites

- JDK 17 or later
- Gradle 7.x or later
- An IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/sajal/invertory_service/
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   ├── port/
│   │       │   └── service/
│   │       └── infrastructure/
│   │           ├── adapter/
│   │           │   ├── in/
│   │           │   └── out/
│   │           ├── config/
│   │           └── metrics/
│   └── resources/
│       ├── application.properties
│       ├── application-prod.properties
│       └── application-stg.properties
└── test/
    └── java/
        └── com/sajal/invertory_service/
            ├── domain/
            └── infrastructure/
```

## Getting Started

### Building the Project

```bash
./gradlew clean build
```

### Running the Application

#### Staging Environment
```bash
./gradlew bootRun --args='--spring.profiles.active=stg'
```

#### Production Environment
```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```

The service will start on port 8081 for staging and port 8080 for production.

## API Documentation

See [API_SCHEMA.md](API_SCHEMA.md) for detailed API documentation.

### Quick API Examples

1. Create an inventory item:
```bash
curl -X POST http://localhost:8081/api/inventory \
  -H "Content-Type: application/json" \
  -H "X-Trace-ID: custom-trace-123" \
  -d '{
    "productName": "Test Product",
    "sku": "TEST-001",
    "quantity": 100,
    "price": 29.99
  }'
```

2. Get all inventory items (with pagination):
```bash
curl -v "http://localhost:8081/api/inventory?page=0&size=20&sort=createdDate,desc"
```

Note: All responses include an `X-Trace-ID` header. If you don't provide one in the request, a UUID will be automatically generated.
```

3. Update an inventory item:
```bash
curl -X PUT http://localhost:8081/api/inventory/1 \
  -H "Content-Type: application/json" \
  -H "If-Match: 0" \
  -d '{
    "productName": "Updated Product",
    "sku": "TEST-001",
    "quantity": 100,
    "price": 39.99
  }'
```

## Error Handling

The service includes comprehensive error handling for:
- Invalid input validation
- Resource not found
- Concurrent modification conflicts
- Business rule violations
- System errors

Each error response includes:
- HTTP status code
- Error code
- Descriptive message
- Additional details when relevant

## Testing

### Running Tests

```bash
./gradlew test
```

### Test Coverage

```bash
./gradlew jacocoTestReport
```

The coverage report will be generated in `build/reports/jacoco/test/html/index.html`

## Monitoring

The service includes:
- Health check endpoints
- Metrics collection
- Performance monitoring
- Logging with different levels

### Health Check

```bash
curl http://localhost:8081/actuator/health
```

### Metrics

```bash
curl http://localhost:8081/actuator/metrics
```

## Configuration

### Available Profiles

- `stg`: Staging environment with H2 database
- `prod`: Production environment (requires external database)

### Configuration Files

- `application.properties`: Common configurations
- `application-stg.properties`: Staging-specific configurations
- `application-prod.properties`: Production-specific configurations

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
