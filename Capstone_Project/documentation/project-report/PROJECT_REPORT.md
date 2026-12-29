# Capstone Project Report — Online Examination and Assessment System (ExamSphere)

## 1. Abstract
ExamSphere is a secure, scalable, full-stack Online Examination and Assessment System designed to digitize university assessments. It enables administrators to oversee platform users and audit activity, faculty members to curate question banks and publish scheduled examinations, and students to attend timed online exams with automatic evaluation and detailed result reviews.

## 2. Problem Statement
Traditional paper-based and disconnected quiz tools suffer from manual grading overhead, insecure answer distribution, lack of server-side timing enforcement, and poor analytics. ExamSphere addresses these limitations using a role-segregated microservices backend, server-authoritative exam timers, idempotent auto-evaluation, and a clean SaaS dashboard UI.

## 3. Technology Stack
- **Frontend:** React 18, Vite 6, JavaScript (ES6+), Tailwind CSS 3, React Router DOM 6, Axios, Lucide React
- **Backend:** Java 21 LTS, Spring Boot 3.4.2, Spring Security, JWT (JJWT 0.12.6), BCrypt, Spring Data JPA, Hibernate, Maven
- **Microservices:** Netflix Eureka (Service Discovery), Spring Cloud Gateway, OpenFeign (Inter-service REST), Apache Kafka (optional KRaft event bus with HTTP fallback)
- **Database:** MySQL 8.0 (11 normalized tables with foreign keys, unique constraints, and indexes)
- **Testing & Docs:** JUnit 5, Mockito, Swagger/OpenAPI (springdoc), Postman Collection

## 4. Key Security & Integrity Guarantees
1. **Password Security:** All passwords hashed using BCrypt before storage.
2. **Stateless JWT Auth & RBAC:** Strict role checks (`ROLE_ADMIN`, `ROLE_FACULTY`, `ROLE_STUDENT`) enforced server-side on every endpoint.
3. **Internal Service Protection:** Cross-service endpoints (`/internal/**`) require `X-Internal-Service-Key` (`ROLE_INTERNAL`).
4. **Answer Confidentiality:** Correct answers (`correctOptionKey`) and explanations are never transmitted to students before submission and evaluation.
5. **Server-Side Timer Authority:** `expiresAt = min(startedAt + durationMinutes, exam.endTime)` is computed and validated on the server.
6. **Duplicate Submission & Result Prevention:** Unique database constraints on `(exam_id, student_id)` in `exam_attempts` and `attempt_id` in `results`, paired with service-layer conflict checks.

## 5. Testing Summary
Unit tests written with JUnit 5 and Mockito verify:
- Authentication (valid login, wrong password rejection, deactivated user blocking, duplicate registration conflict, student registration role assignment)
- Question bank management (MCQ validation, invalid correct key rejection, faculty ownership enforcement, answer hiding in student DTOs)
- Examination lifecycle (draft creation, blocking publish without questions, blocking deletion of published exams)
- Assessment engine (automatic MCQ evaluation, pass/fail calculation, duplicate submission blocking, automatic submission on expiry)
- Result service (idempotent persistence, cross-student access denial, analytics pass% and score distribution)

## 6. Verification Status (Tested vs Optional / Unverified)
- **Tested & Verified (H2 Demo Mode + Microservices Stack):**
  - 10/10 Maven modules build & install cleanly (`mvn -f backend/pom.xml install`).
  - 18/18 JUnit 5 + Mockito unit tests pass (`0` failures, `0` errors).
  - All 7 services register `UP` in Netflix Eureka (`8761`) behind Spring Cloud API Gateway (`8090` used locally to avoid an existing listener on `8080`).
  - Frontend production bundle builds (`vite build`) and dev proxy (`5173`) communicates cleanly with the gateway.
  - Visual Chrome QA (headless Chrome 1440×900 desktop + 390×844 mobile) verified Landing, Login error handling, Student Registration, Admin Dashboard/Users/Reports, Faculty Dashboard/Question Bank/Exams/Analytics (`examId=1`), Student Dashboard/Notifications/Live Exam Timer/Result Review, frontend RBAC redirect, `0` page errors, and `0` unexpected API errors.
  - 7 real screenshots saved under `documentation/screenshots/`.
- **Ready / Optional (Not Live-Executed in This Environment):**
  - **MySQL 8.0 live startup:** `database/schema.sql` and `database/sample-data.sql` are complete and ready, and `application.yml` defaults to MySQL 8. Live execution against MySQL was not performed because the local `root@localhost` password was not supplied.
  - **Apache Kafka broker:** Real `spring-kafka` producers/consumers and `docker-compose.yml` (KRaft mode) are implemented; default runtime uses `KAFKA_ENABLED=false` with reliable REST notification fallback.

