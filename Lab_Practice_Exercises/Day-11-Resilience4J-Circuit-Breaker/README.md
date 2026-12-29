# Day 11 – Circuit Breaker using Resilience4J

## Objective
Integrate **Resilience4J** into Student Service to handle Course Service failures gracefully with a **fallback method** and observe circuit breaker states: `CLOSED`, `OPEN`, and `HALF_OPEN`.

## Configuration (`application.properties`)
- `slidingWindowSize=4`
- `minimumNumberOfCalls=4`
- `failureRateThreshold=50` (opens when >= 50% of calls fail)
- `waitDurationInOpenState=10s` (transitions to `HALF_OPEN` after 10s)
- `permittedNumberOfCallsInHalfOpenState=2`

## How to Run & Simulate Failure
Run from inside `Day-11-Resilience4J-Circuit-Breaker/` (port **`8097`**, no DB or Eureka required):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
1. Call `GET http://localhost:8097/api/students/courses` **4 times** while `course-service` (`8082`) is stopped → fallback returned!
2. Call `GET http://localhost:8097/api/students/cb-state` → state transitions from `CLOSED` → **`OPEN`**.
3. Also inspect `GET http://localhost:8097/actuator/circuitbreakers` and `/actuator/circuitbreakerevents`.
4. Wait `10s`, call again → transitions to **`HALF_OPEN`** (and back to **`CLOSED`** if Course Service recovers!).

## Screenshots to Capture (`screenshots/`)
1. `01-fallback-response.png`
2. `02-cb-state-open.png`
3. `03-actuator-circuitbreakers.png`
