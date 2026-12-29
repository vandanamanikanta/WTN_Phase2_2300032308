# Day 08 – Convert Monolith into Microservices

## Objective
Split the monolithic Student Management application into **3 independent Spring Boot microservices**, each with its own port and MySQL schema.

| Service | Folder | Port | MySQL Schema | Base Path |
|---|---|---:|---|---|
| Student Service | `src/student-service` | `8081` | `student_ms_db` | `/api/students` |
| Course Service | `src/course-service` | `8082` | `course_ms_db` | `/api/courses` |
| Marks Service | `src/marks-service` | `8083` | `marks_ms_db` | `/api/marks` |

## How to Run Each Service
Open 3 terminals with `DB_PASSWORD` set:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN -f src\student-service\pom.xml spring-boot:run -o
& $MVN -f src\course-service\pom.xml spring-boot:run -o
& $MVN -f src\marks-service\pom.xml spring-boot:run -o
```
*(Marks Service also aggregates Student + Course data via `RestTemplate` at `GET http://localhost:8083/api/marks/student/{id}/report`.)*

## Screenshots to Capture (`screenshots/`)
1. `01-three-services-running.png`
2. `02-student-service-postman.png`
3. `03-course-service-postman.png`
4. `04-marks-service-report.png`
