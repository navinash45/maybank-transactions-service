# Banking Records API - generated project

This is an auto-generated minimal Spring Boot project for the 'Banking Records API'.

Run with: `mvn spring-boot:run` (requires Maven and Java 17).

The batch job will run on startup and load `src/main/resources/data/dataSource.txt` into H2.

API endpoints:
- GET /api/v1/transactions
- GET /api/v1/transactions/{id}
- PUT /api/v1/transactions/{id}/description  (body: {"description":"...","version":<int>})
