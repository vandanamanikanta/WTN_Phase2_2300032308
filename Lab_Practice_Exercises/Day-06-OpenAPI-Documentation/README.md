# Day 06 – API Documentation using OpenAPI (Swagger UI)

## Objective
Integrate **Springdoc OpenAPI 3** into the Student Management REST API and document all CRUD endpoints with descriptions, parameters, response codes, and schemas.

## Concepts
- OpenAPI 3.0 specification (`/v3/api-docs`)
- Swagger UI (`/swagger-ui.html`)
- `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`, `@Schema`

## Original Wipro Exercise Requirements
1. Integrate Springdoc OpenAPI.
2. Document GET, POST, PUT, DELETE APIs.
3. Add API descriptions, request parameters, response codes, and schemas.
4. Open Swagger UI and execute the APIs.

## Technologies Used
Java 21, Spring Boot 3.4.2, Spring Web, Validation, `springdoc-openapi-starter-webmvc-ui:2.8.4`, JUnit 5 / MockMvc, Maven 3.9.11

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
- **Swagger UI:** `http://localhost:8095/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8095/v3/api-docs`

## Testing
`& $MVN test -o` — verifies `/v3/api-docs` documents all GET, POST, PUT, DELETE endpoints.

## Screenshots to Capture (`screenshots/`)
1. `01-swagger-ui-overview.png`
2. `02-swagger-get-students.png`
3. `03-swagger-post-execute.png`
4. `04-openapi-json.png`
