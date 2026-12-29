# System Architecture & Database ER Diagrams

## 1. Microservices Architecture Diagram

```mermaid
flowchart TB
    Browser["React 18 + Vite + Tailwind CSS Frontend (Port 5173)"]
    Gateway["Spring Cloud API Gateway (Port 8080)"]
    Eureka["Netflix Eureka Discovery Server (Port 8761)"]

    subgraph Core["Business Microservices"]
        Auth["Auth Service (8081)<br/>JWT, BCrypt, Users, Audit"]
        Question["Question Service (8082)<br/>MCQ & Programming Bank"]
        Exam["Exam Service (8083)<br/>Scheduling, Assignment, Publish"]
        Assess["Assessment Service (8084)<br/>Attempts, Timer, Auto-Eval"]
        Result["Result Service (8085)<br/>Scores, Analytics, Review"]
        Notif["Notification Service (8086)<br/>Alerts, Reminders, Read State"]
    end

    Kafka[("Apache Kafka (9092)<br/>Optional KRaft Mode")]
    DB[("MySQL 8.0<br/>exam_system_db")]

    Browser -->|REST + JWT Bearer| Gateway
    Gateway -.->|Service Discovery| Eureka
    Gateway --> Auth
    Gateway --> Question
    Gateway --> Exam
    Gateway --> Assess
    Gateway --> Result
    Gateway --> Notif

    Exam -.->|OpenFeign| Question
    Assess -.->|OpenFeign| Exam
    Assess -.->|OpenFeign| Question
    Assess -.->|OpenFeign| Result
    Result -.->|OpenFeign| Exam
    Result -.->|OpenFeign| Question
    Result -.->|OpenFeign| Assess
    Notif -.->|OpenFeign| Auth
    Notif -.->|OpenFeign| Exam

    Exam -->|ExamPublishedEvent| Kafka
    Assess -->|ExamSubmittedEvent / ResultGeneratedEvent| Kafka
    Kafka -->|Consumers| Notif

    Auth --> DB
    Question --> DB
    Exam --> DB
    Assess --> DB
    Result --> DB
    Notif --> DB
```

## 2. Database ER Diagram (`exam_system_db`)

```mermaid
erDiagram
    ROLES ||--o{ USERS : assigns
    USERS ||--o{ QUESTIONS : creates
    USERS ||--o{ EXAMS : creates
    USERS ||--o{ EXAM_ATTEMPTS : takes
    USERS ||--o{ RESULTS : earns
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ AUDIT_LOGS : triggers
    QUESTIONS ||--o{ QUESTION_OPTIONS : has
    EXAMS ||--o{ EXAM_QUESTIONS : includes
    QUESTIONS ||--o{ EXAM_QUESTIONS : assigned_to
    EXAMS ||--o{ EXAM_ATTEMPTS : has
    EXAM_ATTEMPTS ||--o{ STUDENT_ANSWERS : records
    QUESTIONS ||--o{ STUDENT_ANSWERS : answered_by
    EXAM_ATTEMPTS ||--|| RESULTS : produces
    EXAMS ||--o{ RESULTS : summarizes

    ROLES {
        bigint id PK
        varchar name UK
        varchar description
    }
    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        bigint role_id FK
        varchar department
        varchar roll_number UK
        boolean active
    }
    QUESTIONS {
        bigint id PK
        text question_text
        varchar subject
        varchar topic
        enum difficulty
        enum question_type
        decimal marks
        varchar correct_option_key
        bigint created_by FK
    }
    QUESTION_OPTIONS {
        bigint id PK
        bigint question_id FK
        varchar option_key
        text option_text
    }
    EXAMS {
        bigint id PK
        varchar title
        varchar subject
        int duration_minutes
        decimal total_marks
        decimal passing_percentage
        datetime start_time
        datetime end_time
        enum status
        bigint created_by FK
    }
    EXAM_QUESTIONS {
        bigint id PK
        bigint exam_id FK
        bigint question_id FK
        int display_order
        decimal marks_override
    }
    EXAM_ATTEMPTS {
        bigint id PK
        bigint exam_id FK
        bigint student_id FK
        datetime started_at
        datetime expires_at
        datetime submitted_at
        enum status
        boolean auto_submitted
    }
    STUDENT_ANSWERS {
        bigint id PK
        bigint attempt_id FK
        bigint question_id FK
        varchar selected_option_key
        text programming_answer
        boolean marked_for_review
        boolean is_correct
        decimal marks_awarded
    }
    RESULTS {
        bigint id PK
        bigint attempt_id FK UK
        bigint exam_id FK
        bigint student_id FK
        decimal total_marks
        decimal obtained_marks
        decimal percentage
        enum status
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        varchar title
        text message
        enum type
        boolean is_read
    }
```
