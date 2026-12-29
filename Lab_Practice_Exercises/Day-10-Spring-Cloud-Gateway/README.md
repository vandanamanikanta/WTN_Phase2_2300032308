# Day 10 – Spring Cloud API Gateway

## Objective
Route all client traffic through a single **Spring Cloud Gateway (`8090`)** using Eureka service discovery (`lb://`).

## Configured Routes
| Gateway Path | Target Service |
|---|---|
| `/api/students/**` | `lb://student-service` |
| `/api/courses/**` | `lb://course-service` |
| `/api/marks/**` | `lb://marks-service` |

## Direct vs Gateway Comparison
- **Direct access:** Clients must know ports `8081`, `8082`, `8083`.
- **Gateway access:** Single entry point `http://localhost:8090`, centralized CORS, routing, and load balancing via Eureka.

## How to Run
> **Port note:** Gateway runs on port **`8090`** because port `8080` is occupied on the local machine.
> **Startup order:** Start **Day-09 Eureka Server (`8761`)** first, then the backend service(s) you want to route (`Day-09/src/student-service` or Day-08 services with Eureka client enabled), then this Gateway.

Run from inside `Day-10-Spring-Cloud-Gateway/`:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$MVN = "C:\Users\manik\.m2\wrapper\dists\apache-maven-3.9.11\03d7e36a140982eea48e22c1dcac01d8862b2550b2939e09a0809bbc5182a5bc\bin\mvn.cmd"
& $MVN spring-boot:run -o
```
Test: `GET http://localhost:8090/api/students`, `GET http://localhost:8090/api/courses`, `GET http://localhost:8090/api/marks`.
*(Routes resolve via Eureka `lb://`; `registry-fetch-interval-seconds=5` keeps discovery fresh.)*

## Screenshots to Capture (`screenshots/`)
1. `01-gateway-student-route.png`
2. `02-gateway-course-route.png`
3. `03-gateway-marks-route.png`
