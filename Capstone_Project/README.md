# ExamSphere — Online Examination and Assessment System

A full-stack college capstone platform built with **React 18 + Vite + Tailwind CSS**, **Java 21 + Spring Boot 3.4 Microservices**, **Spring Cloud Gateway + Eureka + OpenFeign**, **Apache Kafka (optional KRaft)**, and **MySQL 8.0**.

---

## Features

- **Admin Portal:** User management (create/edit/search/filter/activate/deactivate), platform statistics, and real-time audit logs.
- **Faculty Portal:** MCQ (4-option) & programming question bank CRUD, exam creation/scheduling/question assignment/publishing, reminders, submissions viewer, and performance analytics with score distribution.
- **Student Portal:** Upcoming/available/completed exams, instructions screen, distraction-free timed exam console with server-synced countdown timer, mark-for-review, auto-save, auto-submit on expiry, duplicate-submission prevention, and post-exam question-by-question review.
- **Security:** BCrypt password hashing, stateless JWT authentication, RBAC (`ADMIN`, `FACULTY`, `STUDENT`), protected internal service endpoints (`X-Internal-Service-Key`), and answer confidentiality prior to submission.
- **Notifications:** Automatic notifications for published exams, schedule reminders, submission confirmations, and result declarations via Kafka consumers (when enabled) or reliable REST fallback.

---

## Project Structure

```
Capstone-Project/
├── frontend/                   # React 18 + Vite + Tailwind CSS
├── backend/
│   ├── common/                 # Shared JWT, RBAC filter, DTOs, Exceptions, Events
│   ├── eureka-server/          # Port 8761 — Netflix Eureka Discovery
│   ├── api-gateway/            # Port 8080 — Spring Cloud Gateway
│   ├── auth-service/           # Port 8081 — Auth, Users, Roles, Admin Stats & Audit
│   ├── question-service/       # Port 8082 — MCQ & Programming Question Bank
│   ├── exam-service/           # Port 8083 — Exam Lifecycle & Scheduling
│   ├── assessment-service/     # Port 8084 — Attempts, Timer & Auto-Evaluation
│   ├── result-service/         # Port 8085 — Results, Review & Analytics
│   └── notification-service/   # Port 8086 — Kafka Consumers & Notifications
├── database/
│   ├── schema.sql              # Normalized MySQL 8 schema (11 tables)
│   └── sample-data.sql         # Sample CS questions, exams & welcome alerts
├── documentation/
│   ├── architecture/           # Mermaid Microservices & ER Diagrams
│   ├── api-documentation/      # Complete REST API reference
│   ├── project-report/         # Capstone project report
│   └── screenshots/            # Reserved for evaluation screenshots
├── postman/                    # Importable Postman v2.1 collection
├── docker-compose.yml          # Optional Apache Kafka (KRaft mode)
├── start-all.ps1               # One-command launcher (Windows PowerShell)
└── stop-all.ps1                # Stop all started services
```

---

## Demo Login Accounts

| Role | Email | Password |
|---|---|---|
| **Admin** | `admin@examportal.com` | `Admin@123` |
| **Faculty** | `faculty@examportal.com` | `Faculty@123` |
| **Student** | `student@examportal.com` | `Student@123` |

*(Automatically seeded idempotently by `auth-service` on first startup.)*

---

## Quick Start (Windows)

### Prerequisites
- **Java 21 (JDK 21)**
- **MySQL 8.0** running on `localhost:3306`
- **Node.js 20+** and `npm`
- **Maven 3.9+** (or Maven wrapper cache)

### 1. Initialize Database (Optional — JPA also auto-creates tables)
```powershell
mysql -u root -p < database/schema.sql
```

### 2. Build Backend Microservices & Run Unit Tests
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn -f backend/pom.xml install
```

### 3. Install Frontend Dependencies
```powershell
cd frontend
npm install
cd ..
```

### 4. Launch All Services
**Option A — With MySQL 8.0 (recommended for submission):**
```powershell
.\start-all.ps1 -DbUsername "root" -DbPassword "your_mysql_password"
```
*(If port `8080` is already in use on your PC, add `-GatewayPort 8090` — the Vite proxy updates automatically!)*

**Option B — Instant zero-setup demo mode (H2 TCP database in MySQL mode):**
```powershell
.\start-all.ps1 -UseH2Demo -GatewayPort 8090
```

### 5. Load Sample Questions & Exams (after `auth-service` seeds users)
```powershell
mysql -u root -p exam_system_db < database/sample-data.sql
```

### 6. Open the App
- **Web App:** http://localhost:5173
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761

### Optional: Enable Apache Kafka Event Streaming
```powershell
docker compose up -d kafka
.\start-all.ps1 -DbUsername "root" -DbPassword "your_mysql_password" -KafkaEnabled "true"
```

### Stop All Services
```powershell
.\stop-all.ps1
```

---

## Documentation & Screenshots
- [Architecture & ER Diagram](documentation/architecture/architecture-and-er.md)
- [API Reference](documentation/api-documentation/API_REFERENCE.md)
- [Project Report](documentation/project-report/PROJECT_REPORT.md)
- [Screenshots](documentation/screenshots/) (7 real captures: Landing, Admin Dashboard, Question Bank, Exam Management, Live Exam Timer, Result Review, Eureka Registry)
- [Postman Collection](postman/ExamSphere.postman_collection.json) *(update `baseUrl` to `http://localhost:8090` if using `-GatewayPort 8090`)*

## Verification Note
- **Verified live** in H2 demo mode (`-UseH2Demo -GatewayPort 8090`) across all 8 microservices, Eureka, API Gateway, Vite proxy, 18 JUnit 5/Mockito tests, RBAC/isolation/timer auto-submit checks, and headless Chrome visual UI inspection.
- **MySQL 8 & Kafka:** Default backend config targets MySQL 8 (`localhost:3306/exam_system_db`) with complete SQL scripts in `database/`. Live MySQL startup requires your local MySQL password; Kafka (`docker compose up -d kafka`, `-KafkaEnabled "true"`) is optional because REST notification fallback runs automatically when `KAFKA_ENABLED=false`.
