# Order Management API

A RESTful backend API for managing customers, products, and orders.

Built with Java, Spring Boot, PostgreSQL, validation, exception handling, and business rules such as automatic order total calculation and stock reduction.

## Features

- Create and list customers
- Create and list products
- Create orders with items
- Automatically calculate item subtotal and order total
- Automatically reduce product stock when an order is created
- Find orders by ID
- Update order status
- Validate request bodies
- Return custom error responses
- Persist data with PostgreSQL

## Business Rules

When an order is created, the backend:

1. Checks if the customer exists
2. Checks if each product exists
3. Validates if there is enough stock
4. Uses the current product price as the item unit price
5. Calculates each item subtotal
6. Calculates the order total
7. Reduces product stock
8. Saves the order and its items

Order status can be:

- `CREATED`
- `PAID`
- `SHIPPED`
- `CANCELLED`

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Jakarta Validation
- PostgreSQL
- Maven
- JUnit

## API Endpoints

### Customers

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/customers` | Create a customer |
| GET | `/api/v1/customers` | List all customers |
| GET | `/api/v1/customers/{id}` | Find customer by ID |

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/products` | Create a product |
| GET | `/api/v1/products` | List all products |
| GET | `/api/v1/products/{id}` | Find product by ID |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/orders` | Create an order |
| GET | `/api/v1/orders` | List all orders |
| GET | `/api/v1/orders/{id}` | Find order by ID |
| PATCH | `/api/v1/orders/{id}/status` | Update order status |

## Example Requests

### Create Customer

```http
POST /api/v1/customers
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com"
}
```

### Create Product

```http
POST /api/v1/products
Content-Type: application/json

{
  "name": "Mechanical Keyboard",
  "sku": "KEYBOARD-001",
  "price": 99.90,
  "quantity": 10
}
```

### Create Order

```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

## Error Handling

```json
{
  "error": "Insufficient stock for product: Mechanical Keyboard"
}
```

## Database Configuration

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/order_management_db}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

## Running Locally

```sql
CREATE DATABASE order_management_db;
```

```bash
mvnw.cmd spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

## Running Tests

```bash
mvnw.cmd test
```

## Author

Hiago Rossi
