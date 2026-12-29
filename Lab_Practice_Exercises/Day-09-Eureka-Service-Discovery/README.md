# Day 09 – Netflix OSS and Spring Cloud (Eureka + OpenFeign)

## Objective
Run a **Eureka Discovery Server (`8761`)**, register `student-service` (`8081`), `course-service` (`8082`), and `marks-service` (`8083`), and demonstrate service-to-service communication using **OpenFeign + Spring Cloud LoadBalancer**.

## Project Structure
- `src/eureka-server` — Netflix Eureka Server (`8761`)
- `src/student-service` — Eureka Client + `@FeignClient(name = "course-service")` (`8081`)
- Reuse `Day-08-Convert-Monolith-to-Microservices/src/course-service` and `marks-service` (add `spring-cloud-starter-netflix-eureka-client` and `eureka.client.service-url.defaultZone=http://localhost:8761/eureka/` to register them as well).

## How to Run
Run from inside `Day-09-Eureka-Service-Discovery/` using **2 separate PowerShell terminals** (start Eureka first!):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"

# Terminal 1 – Start Eureka Server first (port 8761)
& $MVN -f src\eureka-server\pom.xml spring-boot:run -o

# Terminal 2 – Start Student Service with Eureka Client + OpenFeign (port 8081)
& $MVN -f src\student-service\pom.xml spring-boot:run -o
```
> **Note:** `eureka.server.response-cache-update-interval-ms=3000` is configured so newly registered instances appear quickly on the dashboard (self-preservation disabled for local demos). Both modules are in-memory/no-DB for quick Eureka verification; `Day-08` `course-service`/`marks-service` require `DB_PASSWORD` if you also register them.

3. Open **`http://localhost:8761`** to inspect registered services.
4. Test OpenFeign call: `GET http://localhost:8081/api/students/with-courses` (requires `course-service` registered in Eureka).

## Screenshots to Capture (`screenshots/`)
1. `01-eureka-dashboard.png`
2. `02-openfeign-response.png`
