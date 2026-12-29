# Day 02 – Spring Data JPA and Database Connectivity

## Objective
Connect Spring Boot to **MySQL 8 (`studentdb`)** using Spring Data JPA and Hibernate, perform persistent CRUD operations, and implement custom derived query methods.

## Concepts
- Spring Data JPA, Hibernate ORM, `@Entity`, `JpaRepository`, Derived query methods

## Exercise Requirements
- **Exercise 1:** Create MySQL database `studentdb`, configure `application.properties`, create `Student` entity (`studentId`, `studentName`, `department`, `email`, `marks`), `StudentRepository extends JpaRepository<Student, Long>`, and implement `save()`, `findAll()`, `findById()`, `deleteById()`.
- **Exercise 2:** Add custom repository methods: `findByDepartment()`, `findByStudentName()`, `findByMarksGreaterThan()`.
- **Exercise 3:** Verify records directly in MySQL.

## Technologies Used
- Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Hibernate, MySQL 8, H2 (test scope), JUnit 5, Maven 3.9.11, Postman

## Project Structure
```text
Day-02-Spring-Data-JPA/
├── pom.xml
├── src/
│   ├── main/java/com/wipro/day02/
│   │   ├── Day02Application.java
│   │   ├── entity/Student.java
│   │   ├── repository/StudentRepository.java
│   │   ├── service/StudentService.java
│   │   └── controller/StudentController.java
│   ├── main/resources/application.properties
│   └── test/
│       ├── java/com/wipro/day02/repository/StudentRepositoryTest.java
│       └── resources/application.properties
├── screenshots/
└── README.md
```

## Implementation
Layered `Controller → Service → Repository → MySQL` architecture. Derived query methods are auto-implemented by Spring Data JPA from method names.

## Database Configuration
No hardcoded password is stored. Set your local MySQL credentials via environment variables before running:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```
Create database manually (also enabled via `createDatabaseIfNotExist=true`):
```sql
CREATE DATABASE IF NOT EXISTS studentdb;
```

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
Server runs on **`http://localhost:8091`**.

## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | `/students` | Save student to MySQL |
| GET | `/students` | Get all students |
| GET | `/students/{id}` | Get student by ID |
| PUT | `/students/{id}` | Update student |
| DELETE | `/students/{id}` | Delete student |
| GET | `/students/department/{dept}` | `findByDepartment()` |
| GET | `/students/name/{name}` | `findByStudentName()` |
| GET | `/students/marks-greater-than/{marks}` | `findByMarksGreaterThan()` |

## Testing
- **Automated JPA tests (uses in-memory H2):** `& $MVN test -o`
- **MySQL verification:**
  ```sql
  USE studentdb;
  SELECT * FROM students;
  ```
- **Postman:** Call `POST /students`, restart app, call `GET /students` to verify persistence, then test the 3 custom query endpoints.

## Expected Output
Records persist in MySQL across restarts, and all 3 derived query endpoints return filtered JSON arrays.

## Screenshots
Capture manually and save in `screenshots/`:
1. `01-app-started.png`
2. `02-postman-crud.png`
3. `03-mysql-student-records.png`
4. `04-custom-queries.png`
