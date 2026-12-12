# ShopSphere – E-commerce Product Discovery and Order Management API

Initial capstone starter using Java 17, Spring Boot 3.5.x, Spring Data JPA, Hibernate and MySQL.

## Implemented in this starter
- Spring Boot Maven scaffold
- MySQL configuration through environment variables
- Product and Category JPA entities
- Product repository with JPQL search and pagination
- Product CRUD and search endpoints
- DTOs, request validation and basic global exception handling

## Planned, not yet implemented
- Authentication, JWT and role-based access
- Category CRUD APIs
- Cart and order lifecycle
- Transaction-safe inventory updates
- Third-party delivery-estimate integration
- Comprehensive automated tests
- AWS EC2/RDS deployment

## Requirements
- JDK 17
- Maven 3.6.3 or later
- MySQL 8.x

## Local database
Create a MySQL database named `shopsphere`. Configure environment variables:

```bash
export DB_URL='jdbc:mysql://localhost:3306/shopsphere'
export DB_USERNAME='shopsphere_app'
export DB_PASSWORD='your-local-password'
```

Never commit real credentials. `.env.example` contains placeholders only.

## Run
```bash
mvn clean test
mvn spring-boot:run
```

Base URL: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Initial endpoints
- `POST /api/products`
- `GET /api/products/{id}`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `GET /api/products/search?keyword=phone&page=0&size=10&sortBy=price&direction=ASC`

Example request:
```json
{
  "name": "Demo Phone",
  "description": "Sample product",
  "price": 19999.00,
  "stock": 25,
  "categoryId": null
}
```

## Architecture
Controller → Service → Repository → MySQL. DTOs are used to separate the API contract from JPA entities. Product search uses a JPQL query with optional filters and Spring Data pagination.

## Development and academic integrity
Make commits as features are genuinely completed. Record test evidence and actual deployment details. Disclose AI assistance and external references in the final capstone report as required by your institution.

## Security warning
This starter does not yet implement authentication or authorisation. Do not expose it publicly or deploy it as a production service until those controls are implemented.
