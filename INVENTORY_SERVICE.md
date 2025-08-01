# Inventory Service

## Overview
This microservice is responsible for managing inventory entities with complete CRUD (Create, Read, Update, Delete) operations. The service is built using Spring Boot 3.5.4 with Spring Data JPA for database operations and H2 as the in-memory database.

## Technical Stack
- Java 17
- Spring Boot 3.5.4
- Spring Data JPA
- Hibernate ORM
- H2 Database
- Lombok

## Architecture

### Layers
1. **Controller Layer**: Handles HTTP requests and responses
2. **Service Layer**: Contains business logic and transaction management
3. **Repository Layer**: Handles data persistence
4. **Model/Entity Layer**: Defines the data structure
5. **DTO Layer**: Data Transfer Objects for request/response handling

### Hexagonal Architecture (Ports and Adapters)

This service implements the hexagonal architecture pattern with the following components:

1. **Domain Layer (Core)**: 
   - Contains business entities and business rules
   - Independent of external concerns
   - Has no dependencies on infrastructure or frameworks

2. **Ports**: 
   - Primary/Driving Ports: Service interfaces that expose domain functionality (e.g., InventoryService)
   - Secondary/Driven Ports: Repository interfaces defining data access contracts (e.g., InventoryRepository)

3. **Adapters**:
   - Primary/Driving Adapters: REST controllers translating HTTP requests to domain operations
   - Secondary/Driven Adapters: JPA implementations of repository interfaces

#### Benefits of Hexagonal Architecture
- Clear separation of concerns
- Domain logic isolation from technical details
- Improved testability through dependency inversion
- Easier to adapt to changes in external systems
- Better maintainability and scalability

### SOLID Principles Implementation

The service adheres to the SOLID principles:

1. **Single Responsibility Principle (SRP)**:
   - Each class has one responsibility (e.g., controllers only handle HTTP concerns)
   - Services focused on business logic only
   - Repositories dedicated to data access

2. **Open/Closed Principle (OCP)**:
   - Core domain logic is open for extension but closed for modification
   - New features extend existing components rather than modifying them

3. **Liskov Substitution Principle (LSP)**:
   - Implementations are substitutable for their interfaces
   - Interface contracts are strictly adhered to

4. **Interface Segregation Principle (ISP)**:
   - Client-specific interfaces rather than general-purpose ones
   - Domain-specific repository interfaces
   - Granular service interfaces focused on specific use cases

5. **Dependency Inversion Principle (DIP)**:
   - High-level modules depend on abstractions (interfaces)
   - Low-level modules implement these abstractions
   - Dependencies injected through constructor injection

### Clean Code Standards

The codebase follows these clean code principles:

1. **Meaningful Names**:
   - Classes, methods, and variables named according to their purpose
   - No abbreviations or cryptic naming

2. **Small Functions and Classes**:
   - Methods do one thing and do it well
   - Classes have a single responsibility

3. **Code Organization**:
   - Related code grouped together
   - Logical package structure following the hexagonal architecture

4. **Comments and Documentation**:
   - Self-documenting code with clear naming
   - Comments explain "why" not "how"
   - Javadoc for public APIs

5. **Error Handling**:
   - Proper exception hierarchy
   - Meaningful error messages
   - Centralized exception handling

6. **Testing**:
   - High test coverage
   - Unit tests for domain logic
   - Integration tests for adapters
   - End-to-end tests for critical flows

### Custom API Response Structure
All API endpoints will return a standardized response format:

```json
{
  "status": "SUCCESS|ERROR",
  "data": [ /* array of results or single object */ ],
  "error": "Error message when status is ERROR"
}
```

## API Endpoints

### 1. Create Inventory Item
- **Endpoint**: POST /api/inventory
- **Description**: Creates a new inventory item
- **Request Body**: Inventory details
- **Response**: Created inventory item with status

### 2. Get All Inventory Items
- **Endpoint**: GET /api/inventory
- **Description**: Retrieves all inventory items
- **Response**: List of all inventory items

#### Pagination Support
- **Endpoint**: GET /api/inventory?page={pageNumber}&size={pageSize}&sort={field,direction}
- **Parameters**:
  - `page`: Page number (zero-based, default: 0)
  - `size`: Number of records per page (default: 20)
  - `sort`: Field to sort by and direction (e.g., "name,asc" or "createdDate,desc")
- **Response**: Paginated list of inventory items with metadata:
  ```json
  {
    "status": "SUCCESS",
    "data": {
      "content": [/* array of inventory items */],
      "totalElements": 150,
      "totalPages": 8,
      "pageNumber": 0,
      "pageSize": 20,
      "last": false,
      "first": true
    },
    "error": null
  }
  ```

### 3. Get Inventory Item by ID
- **Endpoint**: GET /api/inventory/{id}
- **Description**: Retrieves a specific inventory item by ID
- **Response**: Requested inventory item or error if not found

### 4. Update Inventory Item
- **Endpoint**: PUT /api/inventory/{id}
- **Description**: Updates an existing inventory item
- **Request Body**: Updated inventory details
- **Response**: Updated inventory item with status
- **Headers**:
  - `ETag`: Current version of the resource
  - `If-Match`: (Required) Current version to ensure optimistic locking

#### Versioning Support
- **Concurrency Control**: Optimistic locking with version fields
- **Implementation**: 
  - Each inventory item has a version field updated on each change
  - The version is returned as an ETag header in responses
  - Updates must include the current version in the If-Match header
  - If versions don't match, a 409 Conflict response is returned

### 5. Delete Inventory Item
- **Endpoint**: DELETE /api/inventory/{id}
- **Description**: Deletes an inventory item by ID
- **Response**: Success status or error message

## Transaction Management

All CRUD operations, particularly updates and deletes, are wrapped in transactions with proper rollback mechanisms:

- **@Transactional** annotation is used at service layer methods
- Automatic rollback for runtime exceptions
- Custom transaction management for complex operations
- Proper error handling and meaningful error messages

### Production-Ready Transaction Management

For a robust production environment, the following transaction management features are implemented:

1. **Transaction Isolation Levels**:
   - Using appropriate isolation levels (`READ_COMMITTED` for most operations)
   - Custom isolation levels for specific operations where needed

2. **Distributed Transactions**:
   - Implementation of JTA (Java Transaction API) for managing distributed transactions if needed
   - Consider adding `spring-boot-starter-jta-atomikos` for distributed transaction management

3. **Transaction Monitoring and Metrics**:
   - Integration with Spring Boot Actuator for transaction statistics
   - Add `spring-boot-starter-actuator` to expose transaction metrics endpoints

4. **Transaction Logging**:
   - Detailed logging of transaction boundaries
   - Recording transaction IDs for audit trails
   - Correlation IDs across microservice transactions

5. **Transaction Timeout Configuration**:
   - Setting appropriate timeout values to prevent hanging transactions
   - Configuration in application.properties:
   ```properties
   spring.transaction.default-timeout=30s
   ```

6. **Custom Transaction Management**:
   - Using `TransactionTemplate` for programmatic transaction control
   - Implementation of custom `PlatformTransactionManager` for complex scenarios

7. **Retry Mechanism for Transient Failures**:
   - Spring Retry integration for automatic retries on transient failures
   - Add `spring-retry` and `spring-boot-starter-aop` for this functionality

### Additional Dependencies for Production Transaction Management

Add to build.gradle:
```gradle
implementation 'org.springframework.boot:spring-boot-starter-actuator'
implementation 'org.springframework.retry:spring-retry'
implementation 'org.springframework.boot:spring-boot-starter-aop'
// For distributed transactions if needed:
// implementation 'org.springframework.boot:spring-boot-starter-jta-atomikos'
```

## Implementation Details

### Inventory Entity
The core entity will contain fields such as:
- ID (auto-generated)
- Product name
- SKU (Stock Keeping Unit)
- Quantity
- Price
- Created date
- Last updated date
- Version (for optimistic locking)

### Custom API Response
A `CustomApiResponse<T>` class will be implemented to standardize all API responses:

```java
public class CustomApiResponse<T> {
    private String status;
    private T data;
    private String error;
    
    // Constructors, getters, and setters
    
    public static <T> CustomApiResponse<T> success(T data) {
        return new CustomApiResponse<>("SUCCESS", data, null);
    }
    
    public static <T> CustomApiResponse<T> error(String errorMessage) {
        return new CustomApiResponse<>("ERROR", null, errorMessage);
    }
}
```

## Error Handling

The service implements global exception handling using `@ControllerAdvice` to catch and process:
- EntityNotFoundException
- ConstraintViolationException
- DataIntegrityViolationException
- General runtime exceptions

## Database Configuration

Using H2 in-memory database for development with options to configure other databases for production.

## Testing

Unit and integration tests for all layers:
- Controller tests using MockMvc
- Service layer tests with Mockito
- Repository tests with TestEntityManager
- End-to-end tests for the complete flow
