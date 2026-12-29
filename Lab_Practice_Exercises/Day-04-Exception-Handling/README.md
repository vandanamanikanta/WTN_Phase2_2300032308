# Day 04 – Exception Handling and REST API Validation

## Objective
Implement custom business exceptions, global exception handling with `@ControllerAdvice`, and Jakarta Bean Validation with `@Valid`.

## Concepts
- Custom Exceptions (`StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`)
- `@ControllerAdvice`, `@ExceptionHandler`
- Jakarta Validation (`@NotBlank`, `@Email`, `@DecimalMin`, `@DecimalMax`, `@Valid`)

## Exercise Requirements
- **Exercise 1:** Custom exceptions: `StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`.
- **Exercise 2:** Global exception handler using `@ControllerAdvice` and `@ExceptionHandler`.
- **Exercise 3:** Validate non-empty name, valid email, and marks `0–100` using `@Valid`.

## Technologies Used
- Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Spring Validation, MySQL 8, H2 (test), JUnit 5, MockMvc, Maven 3.9.11, Postman

## Project Structure
```text
Day-04-Exception-Handling/
├── pom.xml
├── src/
│   ├── main/java/com/wipro/day04/
│   │   ├── Day04Application.java
│   │   ├── entity/Student.java
│   │   ├── exception/
│   │   │   ├── StudentNotFoundException.java
│   │   │   ├── DuplicateStudentException.java
│   │   │   ├── InvalidMarksException.java
│   │   │   ├── ErrorResponse.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── repository/StudentRepository.java
│   │   ├── service/StudentService.java
│   │   └── controller/StudentController.java
│   ├── main/resources/application.properties
│   └── test/java/com/wipro/day04/ValidationAndExceptionTest.java
├── screenshots/
└── README.md
```

## Implementation
`GlobalExceptionHandler` converts exceptions into structured JSON `ErrorResponse` payloads with `timestamp`, `status`, `error`, `message`, `path`, and `fieldErrors`.

## Database Configuration
Uses `student_validation_db` via `DB_USERNAME` / `DB_PASSWORD` env vars (no hardcoded password).

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
Server runs on **`http://localhost:8093`**.

## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | `/students` | Create validated student (`400` invalid, `409` duplicate) |
| GET | `/students` | List students |
| GET | `/students/{id}` | Get student (`404` if missing) |
| PATCH | `/students/{id}/marks?marks=95` | Update marks (`400` if outside `0–100`) |
| DELETE | `/students/{id}` | Delete student (`404` if missing) |

## Testing
- **Automated integration tests:** `& $MVN test -o` (covers all 7 cases above!)
- **Postman (`http://localhost:8093`):** Test valid POST, blank name, bad email, marks `150`, duplicate email, `PATCH /students/1/marks?marks=-5`, and `GET /students/999`.

## Expected Output
Invalid payloads return `400 Bad Request` with `fieldErrors`; duplicate email returns `409 Conflict`; unknown ID returns `404 Not Found`.

## Screenshots
Capture manually and save in `screenshots/`:
1. `01-valid-request.png`
2. `02-invalid-name.png`
3. `03-invalid-email.png`
4. `04-invalid-marks.png`
5. `05-custom-exception-response.png` (`404` or `409`)
