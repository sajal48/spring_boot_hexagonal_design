# Inventory Service API Documentation

## Base URL
```
/api/inventory
```

## Request Headers
All requests can include the following optional header:
- `X-Trace-ID`: A unique identifier for tracing the request through the system. If not provided, a UUID will be generated.

## Response Headers
All responses include:
- `X-Trace-ID`: The trace ID from the request, or a generated UUID if none was provided
- Other endpoint-specific headers as documented below

## Endpoints

### 1. Create Inventory
- **Method:** POST
- **Path:** `/`
- **Description:** Creates a new inventory item

#### Request Body
```json
{
  "productName": "string",
  "sku": "string",
  "quantity": "integer",
  "price": "decimal"
}
```

**Validation Rules:**
- `productName`: Required, max 255 characters
- `sku`: Required, max 100 characters, alphanumeric with hyphens and underscores only
- `quantity`: Required, non-negative integer
- `price`: Required, non-negative decimal with max 8 integer digits and 2 decimal places

#### Response
- **Status:** 201 Created
- **Headers:** 
  - `ETag`: Version number of the created inventory
- **Body:**
```json
{
  "success": true,
  "data": {
    "id": "long",
    "productName": "string",
    "sku": "string",
    "quantity": "integer",
    "price": "decimal",
    "version": "long",
    "createdDate": "datetime",
    "lastModifiedDate": "datetime"
  }
}
```

### 2. Get All Inventory
- **Method:** GET
- **Path:** `/`
- **Description:** Retrieves all inventory items with optional pagination

#### Query Parameters
- `page` (optional): Page number (default: 0)
- `size` (optional): Items per page (default: 20)
- `sort` (optional): Sort field and direction (default: "createdDate,desc")

#### Response
- **Status:** 200 OK
- **Body:** 
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "long",
        "productName": "string",
        "sku": "string",
        "quantity": "integer",
        "price": "decimal",
        "version": "long",
        "createdDate": "datetime",
        "lastModifiedDate": "datetime"
      }
    ],
    "totalElements": "long",
    "totalPages": "integer",
    "pageNumber": "integer",
    "pageSize": "integer",
    "last": "boolean",
    "first": "boolean"
  }
}
```

### 3. Get Inventory by ID
- **Method:** GET
- **Path:** `/{id}`
- **Description:** Retrieves a specific inventory item by ID

#### Response
- **Status:** 200 OK
- **Headers:**
  - `ETag`: Version number of the inventory
- **Body:**
```json
{
  "success": true,
  "data": {
    "id": "long",
    "productName": "string",
    "sku": "string",
    "quantity": "integer",
    "price": "decimal",
    "version": "long",
    "createdDate": "datetime",
    "lastModifiedDate": "datetime"
  }
}
```

### 4. Update Inventory
- **Method:** PUT
- **Path:** `/{id}`
- **Description:** Updates an existing inventory item

#### Headers Required
- `If-Match`: Current version number of the inventory item (for optimistic locking)

#### Request Body
```json
{
  "productName": "string",
  "sku": "string",
  "quantity": "integer",
  "price": "decimal"
}
```

#### Response
- **Status:** 200 OK
- **Headers:**
  - `ETag`: New version number of the inventory
- **Body:** Same as Get Inventory response

### 5. Reduce Quantity
- **Method:** POST
- **Path:** `/{id}/reduce`
- **Description:** Reduces the quantity of an inventory item

#### Request Body
```json
{
  "amount": "integer"
}
```

#### Response
- **Status:** 200 OK
- **Headers:**
  - `ETag`: New version number of the inventory
- **Body:** Same as Get Inventory response

### 6. Increase Quantity
- **Method:** POST
- **Path:** `/{id}/increase`
- **Description:** Increases the quantity of an inventory item

#### Request Body
```json
{
  "amount": "integer"
}
```

#### Response
- **Status:** 200 OK
- **Headers:**
  - `ETag`: New version number of the inventory
- **Body:** Same as Get Inventory response

### 7. Delete Inventory
- **Method:** DELETE
- **Path:** `/{id}`
- **Description:** Deletes an inventory item

#### Response
- **Status:** 200 OK
- **Body:**
```json
{
  "success": true
}
```

## Error Responses
All endpoints may return the following error responses:

### 400 Bad Request
```json
{
  "success": false,
  "error": {
    "code": "string",
    "message": "string",
    "details": {}
  }
}
```

### 404 Not Found
```json
{
  "success": false,
  "error": {
    "code": "RESOURCE_NOT_FOUND",
    "message": "Resource not found",
    "details": {}
  }
}
```

### 409 Conflict
```json
{
  "success": false,
  "error": {
    "code": "OPTIMISTIC_LOCK_ERROR",
    "message": "The resource has been modified by another user",
    "details": {}
  }
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "error": {
    "code": "INTERNAL_SERVER_ERROR",
    "message": "An unexpected error occurred",
    "details": {}
  }
}
```
