# Day 05 – Spring Testing and Mocking

## Objective
Write **JUnit 5 + Mockito** unit tests for `StudentService` (without a real database) and **MockMvc** integration tests for `StudentController`.

## Concepts
- JUnit 5 (`@Test`, assertions)
- Mockito (`@Mock`, `@InjectMocks`, `when()`, `thenReturn()`, `verify()`)
- Spring MVC Testing (`@WebMvcTest`, `@MockitoBean`, `MockMvc`)

## Exercise Requirements
- **Exercise 1 & 2:** JUnit + Mockito tests for `StudentService`: creation, retrieval, not found, deletion.
- **Exercise 3:** `MockMvc` tests for `GET /students`, `GET /students/{id}`, `POST /students`, `PUT /students/{id}`, `DELETE /students/{id}`.

## Technologies Used
- Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, MySQL 8 (runtime), JUnit 5, Mockito, MockMvc, Maven 3.9.11

## Project Structure
```text
Day-05-Spring-Testing/
├── pom.xml
├── src/
│   ├── main/java/com/wipro/day05/
│   │   ├── Day05Application.java
│   │   ├── entity/Student.java
│   │   ├── exception/{StudentNotFoundException,GlobalExceptionHandler}.java
│   │   ├── repository/StudentRepository.java
│   │   ├── service/StudentService.java
│   │   └── controller/StudentController.java
│   ├── main/resources/application.properties
│   └── test/java/com/wipro/day05/
│       ├── service/StudentServiceTest.java
│       └── controller/StudentControllerTest.java
├── screenshots/
└── README.md
```

## Implementation
- `StudentServiceTest` mocks `StudentRepository` with `@Mock` and injects it into `StudentService` with `@InjectMocks` (zero database needed!).
- `StudentControllerTest` uses `@WebMvcTest(StudentController.class)` + `@MockitoBean` + `MockMvc` to verify HTTP status codes and JSON responses.

## Database Configuration
Default runtime uses `studentdb` via `DB_USERNAME` / `DB_PASSWORD` env vars. **All tests run completely without MySQL.**

## How to Run Tests
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN test -o
```
To run the REST app (port `8094`):
```powershell
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
& $MVN spring-boot:run -o
```

## Viewing Test Results
Check the Maven console summary AND the generated Surefire reports:
```text
target/surefire-reports/com.wipro.day05.service.StudentServiceTest.txt
target/surefire-reports/com.wipro.day05.controller.StudentControllerTest.txt
```

## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| GET | `/students` | List all students |
| GET | `/students/{id}` | Get student (`404` if missing) |
| POST | `/students` | Create student (`201`) |
| PUT | `/students/{id}` | Update student |
| DELETE | `/students/{id}` | Delete student |

## Testing
9 automated tests across `StudentServiceTest` (4 Mockito unit tests) and `StudentControllerTest` (5 MockMvc tests).

## Expected Output
`Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`.

## Screenshots
Capture manually and save in `screenshots/`:
1. `01-junit-mockito-results.png`
2. `02-mockmvc-results.png`
3. `03-surefire-report.png`
