# Day 14 – Backend Mini Project (Student Management Microservices)

> **Important:** This is the Wipro **lab** Backend Mini Project (`Student Management Microservices`). Your assigned capstone (**ExamSphere – Online Examination and Assessment System**) remains completely separate inside `Capstone_Project/`.

## Objective
Integrate every Backend Day 01–12 component into one cohesive **Student Management Microservices** architecture:

```mermaid
flowchart TB
    Client["Postman / React / Angular"] --> GW["API Gateway (8090)<br/>Day-10"]
    GW -.-> EU["Eureka Server (8761)<br/>Day-09"]
    GW --> STU["Student Service (8081)<br/>Day-08 + Swagger + JUnit"]
    GW --> CRS["Course Service (8082)<br/>Day-08"]
    GW --> MRK["Marks Service (8083)<br/>Day-08"]
    STU -.-> CB["Resilience4J CB (8097)<br/>Day-11"]
    STU -.-> KF["Kafka Producer/Consumer (8098)<br/>Day-12 · topic: student-events"]
    STU --> DB1[("student_ms_db")]
    CRS --> DB2[("course_ms_db")]
    MRK --> DB3[("marks_ms_db")]
```

## Components Mapped to Existing Runnable Lab Modules (Zero Duplication!)
| Requirement | Location | Port |
|---|---|---:|
| Eureka Server | `../Day-09-Eureka-Service-Discovery/src/eureka-server` | `8761` |
| API Gateway | `../Day-10-Spring-Cloud-Gateway` | `8090` |
| Student Service | `../Day-08-Convert-Monolith-to-Microservices/src/student-service` | `8081` |
| Course Service | `../Day-08-Convert-Monolith-to-Microservices/src/course-service` | `8082` |
| Marks Service | `../Day-08-Convert-Monolith-to-Microservices/src/marks-service` | `8083` |
| Resilience4J Circuit Breaker | `../Day-11-Resilience4J-Circuit-Breaker` | `8097` |
| Kafka Producer / Consumer | `../Day-12-Kafka-Event-Driven-Microservices` | `8098` |
| OpenAPI / Swagger UI | `../Day-06-OpenAPI-Documentation` | `8095` |
| JUnit 5 + Mockito + MockMvc | `../Day-05-Spring-Testing` | — |
| SQL Scripts | `src/init-databases.sql` | — |
| Postman Collection | `src/StudentManagement-MiniProject.postman_collection.json` | — |

## How to Start the Mini Project
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
# 1. Run src/init-databases.sql in MySQL
# 2. Optional Kafka: docker compose -f ..\Day-12-Kafka-Event-Driven-Microservices\docker-compose.yml up -d kafka
# 3. Start Eureka, then Student/Course/Marks, then API Gateway, CB, and Kafka modules.
```

## Screenshots to Capture (`screenshots/`)
1. `01-mini-project-eureka.png`
2. `02-gateway-endpoints.png`
3. `03-resilience4j-fallback.png`
4. `04-kafka-event-flow.png`
5. `05-junit-tests-pass.png`
