# Order Management API

Separate Spring Boot project for managing products and orders in an online store using explicit `ObjectMapper` conversions.

## Features

- `Product`, `Customer`, and `StoreOrder` entities
- CRUD operations for products
- Create, read, update, and delete operations for orders
- Explicit `ObjectMapper.readValue(...)` and `ObjectMapper.writeValueAsString(...)` in the REST controllers
- Validation and centralized error handling
- H2 in-memory database
- Integration tests

## Main Endpoints

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `POST /api/orders`
- `GET /api/orders/{id}`
- `PUT /api/orders/{id}`
- `DELETE /api/orders/{id}`

## Run

```bash
mvn spring-boot:run
```

## Test

```bash
mvn test
```
