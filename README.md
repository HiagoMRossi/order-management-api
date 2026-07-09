# Order Management API

[![CI](https://github.com/HiagoMRossi/order-management-api/actions/workflows/ci.yml/badge.svg)](https://github.com/HiagoMRossi/order-management-api/actions/workflows/ci.yml)

REST API for managing customers, products, and orders, built with Java 21, Spring Boot, Spring Data JPA, Bean Validation, PostgreSQL, and Maven.

Order Management API helps model a basic sales workflow with customers, products, stock reservation, order status transitions, cancellation, and stock restoration.

## Features

- Create and list customers
- Create and list products
- Create orders with multiple items
- Automatically calculate item subtotals and order totals
- Automatically reduce product stock when an order is created
- Restore product stock when an order is cancelled
- Find orders by ID
- Update order status
- Cancel orders through a dedicated endpoint
- List orders with pagination and optional status filtering
- Validate request bodies
- Return custom error responses with specific HTTP status codes
- PostgreSQL persistence
- Unit, controller, and H2-backed integration tests
- OpenAPI documentation with Swagger UI

## Business Rules

When an order is created, the API:

1. Checks if the customer exists
2. Checks if each product exists
3. Validates available stock
4. Uses the current product price as the item unit price
5. Calculates each item subtotal
6. Calculates the order total
7. Reduces product stock
8. Saves the order and its items

Order status values:

- `CREATED`
- `PAID`
- `SHIPPED`
- `CANCELLED`

Allowed status transitions:

| Current status | Next status |
|---|---|
| `CREATED` | `PAID` |
| `PAID` | `SHIPPED` |
| `CREATED` | `CANCELLED` |
| `PAID` | `CANCELLED` |

Shipped orders cannot be cancelled. When an order is cancelled, the API restores the stock for each product in the order.

## Architecture

- `controller`: REST endpoints for customers, products, and orders
- `service`: business rules for product, customer, and order workflows
- `repository`: Spring Data JPA repositories
- `entity`: JPA entities and relationships
- `dto`: request and response payloads
- `exception`: global API error handling
- `enums`: order status model

The application uses a layered architecture where controllers expose the HTTP API, services enforce business rules, and repositories handle database access.

## API Endpoints

### Customers

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/customers` | Create a customer |
| GET | `/api/v1/customers` | List customers |
| GET | `/api/v1/customers/{id}` | Find customer by ID |

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/products` | Create a product |
| GET | `/api/v1/products` | List products |
| GET | `/api/v1/products/{id}` | Find product by ID |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/orders` | Create an order |
| GET | `/api/v1/orders?page=0&size=10&status=CREATED` | List orders with pagination and optional status filter |
| GET | `/api/v1/orders/{id}` | Find order by ID |
| PATCH | `/api/v1/orders/{id}/status` | Update order status |
| PATCH | `/api/v1/orders/{id}/cancel` | Cancel an order and restore stock |

## Example Requests

Create customer:

```json
{
  "name": "John Doe",
  "email": "john.doe@example.com"
}
```

Create product:

```json
{
  "name": "Mechanical Keyboard",
  "sku": "KEYBOARD-001",
  "price": 99.90,
  "quantity": 10
}
```

Create order:

```json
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

List paid orders:

```http
GET /api/v1/orders?status=PAID&page=0&size=10
```

Update order status:

```json
{
  "status": "PAID"
}
```

Error response:

```json
{
  "error": "Cannot change order status from SHIPPED to CANCELLED"
}
```

## Error Handling

| Status | Scenario |
|---|---|
| `400 Bad Request` | Invalid request body |
| `404 Not Found` | Customer, product, or order does not exist |
| `409 Conflict` | Duplicate SKU, duplicate e-mail, insufficient stock, or invalid order status transition |

## OpenAPI

After starting the application, access:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/order_management_db` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password for local development |
| `DDL_AUTO` | `update` | Hibernate schema strategy |
| `SHOW_SQL` | `false` | Enables SQL logging |
| `FORMAT_SQL` | `false` | Formats SQL logs |

See `src/main/resources/application-example.properties` for a complete example.

## Running with Docker

Start PostgreSQL:

```bash
docker compose up -d
```

Run the API:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Running Tests

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Tests use an in-memory H2 database so they can run locally and in CI without a PostgreSQL dependency.

## Technical Decisions

- PostgreSQL is used as the production-like relational database.
- Order creation owns the stock reduction rule to keep inventory changes consistent with checkout.
- Order cancellation restores stock to keep inventory consistent when checkout is reverted.
- Order status transitions are explicit to avoid invalid lifecycle changes.
- Paginated order responses use a stable API DTO instead of exposing Spring Data internals directly.
- Database credentials are read from environment variables instead of being hardcoded.
- H2 is used only for automated tests to keep CI fast and reproducible.
- OpenAPI is generated from the Spring MVC controllers with springdoc-openapi.

## Future Improvements

- Add Flyway database migrations
- Add Testcontainers integration tests
- Add Dockerfile for the API service
- Add authentication and authorization
- Add update and delete endpoints for customers and products

## License

This project is licensed under the MIT License.
