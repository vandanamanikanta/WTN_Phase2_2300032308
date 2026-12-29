# Day 12 – Event-Driven Microservices with Apache Kafka

## Objective
Implement a **Kafka Producer** and **Kafka Consumer** using topic **`student-events`** following the workflow:
`Student Registration → Kafka Producer → student-events → Kafka Consumer → Marks Service`.

## Run With Real Kafka Broker (Docker KRaft)
Run from inside `Day-12-Kafka-Event-Driven-Microservices/`:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"

# Option A: Real Kafka broker (requires Docker Desktop running)
docker compose up -d kafka
$env:KAFKA_ENABLED = "true"
& $MVN spring-boot:run -o

# Option B: Quick local demo without Docker (uses in-process fallback)
$env:KAFKA_ENABLED = "false"
& $MVN spring-boot:run -o
```
*(When `KAFKA_ENABLED=false`, automated tests and quick local demos use a documented in-process fallback so tests pass even without Docker.)*

## Test Endpoints (`http://localhost:8098`)
- `POST /api/events/register` — publishes `StudentRegisteredEvent`
- `GET /api/events/marks-received` — lists events consumed by Marks Service

## Screenshots to Capture (`screenshots/`)
1. `01-kafka-broker-started.png`
2. `02-producer-post.png`
3. `03-consumer-log-and-get.png`
