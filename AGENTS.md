# AGENTS.md

## Project
This is a Java 21 Spring Boot 3.x backend project named order-management-api.

## Goal
Build a clean beginner-friendly portfolio API for order management with real business rules.

## Stack
- Java 21
- Maven
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- Jakarta Validation
- PostgreSQL
- JUnit / MockMvc later

## Base package
com.hiagomrossi.ordermanagementapi

## Package structure
Use these packages:
- controller
- dto
- entity
- enums
- exception
- repository
- service

## Domain
Entities:
- Customer
- Product
- Order
- OrderItem

Enum:
- OrderStatus with CREATED, PAID, SHIPPED, CANCELLED

## Rules
- Do not use Lombok.
- Do not add Spring Security.
- Keep the code simple and readable.
- Prefer constructor injection for services/controllers.
- Use BigDecimal for money.
- Use LocalDateTime for timestamps.
- Use Jakarta Persistence and Jakarta Validation imports.
- Do not create unnecessary abstractions.
- Do not change package names.
- Do not rename the project.
- Do not add Docker, Flyway, Swagger, MapStruct, or Testcontainers unless explicitly requested.
- After changing code, explain briefly what changed.
