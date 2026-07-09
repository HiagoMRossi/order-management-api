# Order Management API

REST API for managing customers, products, and orders, built with Java 21, Spring Boot, Spring Data JPA, Bean Validation, PostgreSQL, and Maven.

## Features

- Create and list customers
- Create and list products
- Create orders with multiple items
- Automatically calculate item subtotals and order totals
- Automatically reduce product stock when an order is created
- Find orders by ID
- Update order status
- Validate request bodies
- Return custom error responses
- PostgreSQL persistence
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
| GET | `/api/v1/orders` | List orders |
| GET | `/api/v1/orders/{id}` | Find order by ID |
| PATCH | `/api/v1/orders/{id}/status` | Update order status |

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
- Database credentials are read from environment variables instead of being hardcoded.
- H2 is used only for automated tests to keep CI fast and reproducible.
- OpenAPI is generated from the Spring MVC controllers with springdoc-openapi.

## Future Improvements

- Add service and controller tests for order workflows
- Add Flyway database migrations
- Add pagination and filtering
- Add Testcontainers integration tests
- Add Dockerfile for the API service
- Add authentication and authorization

## License

This project is licensed under the MIT License.
