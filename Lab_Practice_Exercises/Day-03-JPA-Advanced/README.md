# Day 03 – Spring Data JPA Advanced Operations

## Objective
Implement **pagination, sorting, department filtering, all three JPA entity relationships (1:1, 1:M, M:M), and custom JPQL queries**.

## Concepts
- `Pageable`, `PageRequest`, `Sort`
- `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`, `@JoinColumn`, `@JoinTable`
- Custom JPQL via `@Query` and `@Param`

## Exercise Requirements
- **Exercise 1:** Pagination page-by-page, sort by name, sort by marks, filter by department.
- **Exercise 2:** Entity relationships:
  1. `Student` ↔ `Address` (**One-to-One**)
  2. `Department` ↔ `Student` (**One-to-Many / Many-to-One**)
  3. `Student` ↔ `Course` (**Many-to-Many** via `student_courses`)
- **Exercise 3:** Custom JPQL queries to retrieve student data.

## Technologies Used
- Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Hibernate, MySQL 8, H2 (tests), JUnit 5, Maven 3.9.11, Postman

## Project Structure
```text
Day-03-JPA-Advanced/
├── pom.xml
├── src/
│   ├── main/java/com/wipro/day03/
│   │   ├── Day03Application.java
│   │   ├── config/DataSeeder.java
│   │   ├── entity/{Address,Department,Course,Student}.java
│   │   ├── repository/{Student,Department,Course}Repository.java
│   │   └── controller/StudentAdvancedController.java
│   ├── main/resources/application.properties
│   └── test/java/com/wipro/day03/repository/StudentAdvancedRepositoryTest.java
├── screenshots/
└── README.md
```

## Implementation
- `Address` mapped via `@OneToOne` + `@JoinColumn(name = "address_id")`.
- `Department` mapped via `@OneToMany(mappedBy = "department")` and `Student` via `@ManyToOne` + `@JoinColumn(name = "department_id")`.
- `Course` mapped via `@ManyToMany` + `@JoinTable(name = "student_courses")`.
- `@JsonIgnore` prevents circular JSON serialization.
- `DataSeeder` seeds 5 students, 2 departments, and 3 courses on first startup.

## Database Configuration
Uses separate schema **`student_advanced_db`** so Day 02 (`studentdb`) is not conflicted.
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
Server runs on **`http://localhost:8092`**.

## API Endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/students` | Create student with address, department & courses |
| GET | `/students/paged?page=0&size=2&sortBy=marks&dir=desc&department=CSE` | Pagination + sorting + dept filter |
| GET | `/students/sort/by-name?dir=asc` | Sort by student name |
| GET | `/students/sort/by-marks?dir=desc` | Sort by marks |
| GET | `/students/jpql/top-scorers?minMarks=85` | JPQL top scorers |
| GET | `/students/jpql/department/{dept}` | JPQL department lookup |
| GET | `/students/jpql/course/{course}` | JPQL course enrollment lookup |
| GET | `/students/jpql/count-by-department` | JPQL `GROUP BY` count |
| GET | `/students/departments` | List departments |
| GET | `/students/courses` | List courses |

## Testing
- **Automated JPA test:** `& $MVN test -o`
- **Postman (`http://localhost:8092`):** Test `/students/paged`, `/students/sort/by-name`, `/students/sort/by-marks`, and all `/students/jpql/*` endpoints.

## Expected Output
Paginated `Page<Student>` responses, sorted lists, nested `address`/`department`/`courses` JSON objects, and accurate JPQL results.

## Screenshots
Capture manually and save in `screenshots/`:
1. `01-pagination-output.png`
2. `02-sorting-output.png`
3. `03-relationship-records.png` (MySQL tables + join table `student_courses`)
4. `04-jpql-query-results.png`
