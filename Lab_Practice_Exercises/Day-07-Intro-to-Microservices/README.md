# Day 07 – Introduction to Microservices (Monolith Baseline)

## Objective
Build a **Monolithic Student Management application** with 4 modules (`Student`, `Course`, `Marks`, `Department`) inside one Spring Boot JAR, map module dependencies, and compare Monolithic vs Microservices architectures.

## Monolithic Architecture Diagram
```mermaid
flowchart TB
    Client["Postman / Browser"] --> App["Single Spring Boot Application (Port 8096)"]
    subgraph App["Monolith JAR"]
        S["Student Module"]
        C["Course Module"]
        M["Marks Module"]
        D["Department Module"]
    end
    S --> D
    M --> S
    M --> C
    App --> DB[("Single MySQL DB: student_monolith_db")]
```

## Module Dependencies
- **Student → Department** (`departmentId`)
- **Marks → Student** (`studentId`)
- **Marks → Course** (`courseId`)

## Monolithic vs Microservices
| Aspect | Monolithic | Microservices |
|---|---|---|
| Deployment | Single JAR | Independent service JARs |
| Database | Shared single database | Database/schema per service |
| Scaling | Scale entire app | Scale only busy services |
| Fault Isolation | One crash can stop all | Isolated failure + fallback |
| Complexity | Low initially | Higher (Eureka, Gateway, tracing) |

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
& "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd" spring-boot:run -o
```
Test: `POST/GET` `/api/departments`, `/api/courses`, `/api/students`, `/api/marks` on **`http://localhost:8096`**.
Tests: `mvn test -o` (runs all 4 modules on H2).

## Screenshots to Capture (`screenshots/`)
1. `01-monolith-running.png`
2. `02-postman-4-modules.png`
3. `03-architecture-diagram.png`
