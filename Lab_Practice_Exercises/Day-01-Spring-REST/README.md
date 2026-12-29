# Day 01 – Spring REST API Fundamentals

## Objective
Create an in-memory **Student Management REST API** using Spring Boot and perform CRUD operations over HTTP/JSON.

## Concepts
- Spring REST
- HTTP methods (`GET`, `POST`, `PUT`, `DELETE`)
- REST architecture & HTTP status codes (`200`, `201`, `404`)

## Exercise Requirements
- **Exercise 1:** Create a Spring Boot Student Management app with:
  - `Student` fields: `studentId`, `studentName`, `department`, `email`, `marks`
  - `StudentController` endpoints: `GET /students`, `GET /students/{id}`, `POST /students`, `PUT /students/{id}`, `DELETE /students/{id}`
  - In-memory `List<Student>` seeded with 2 sample records (no database in Day 01)
- **Exercise 2:** Test all endpoints using Postman.

## Technologies Used
- Java 21, Spring Boot 3.4.2, Spring Web, Maven 3.9.11, JUnit 5 / MockMvc, Postman

## Project Structure
```text
Day-01-Spring-REST/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/wipro/day01/
│   │   │   ├── Day01Application.java
│   │   │   ├── model/Student.java
│   │   │   └── controller/StudentController.java
│   │   └── resources/application.properties
│   └── test/java/com/wipro/day01/controller/StudentControllerTest.java
├── screenshots/
└── README.md
```

## Implementation
- `Student` POJO with default constructor (for Jackson JSON binding), all-arg constructor, and getters/setters.
- `StudentController` uses `@RestController`, `@RequestMapping("/students")`, `@PathVariable`, `@RequestBody`, and `AtomicLong` ID generation.

## Database Configuration
Not required for Day 01 (in-memory `ArrayList<Student>`). MySQL + JPA begin in **Day 02**.

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
Server runs on **`http://localhost:8089`** (avoids port `8080` conflict).

## API Endpoints
| Method | Endpoint | Status Codes | Description |
|---|---|---|---|
| GET | `/students` | `200` | List all students |
| GET | `/students/{id}` | `200`, `404` | Get student by ID |
| POST | `/students` | `201` | Create new student (auto ID) |
| PUT | `/students/{id}` | `200`, `404` | Update student |
| DELETE | `/students/{id}` | `200`, `404` | Delete student |

## Testing
- **Automated test:** `& $MVN test -o`
- **Postman (`http://localhost:8089`):**
  1. `GET /students`
  2. `POST /students` body: `{"studentName":"Kiran Rao","department":"IT","email":"kiran@college.edu","marks":88.5}`
  3. `GET /students/3`
  4. `PUT /students/3` body: `{"studentName":"Kiran Rao","department":"IT","email":"kiran@college.edu","marks":93.0}`
  5. `DELETE /students/3`
  6. `GET /students/999` (expect `404 Not Found`)

## Expected Output
CRUD operations succeed via REST APIs with accurate JSON responses and `404` for unknown IDs.

## Screenshots
Capture manually and save in `screenshots/`:
1. `01-server-started.png` (Tomcat started on port `8089`)
2. `02-get-students.png`
3. `03-post-student.png`
4. `04-put-student.png`
5. `05-delete-student.png`
