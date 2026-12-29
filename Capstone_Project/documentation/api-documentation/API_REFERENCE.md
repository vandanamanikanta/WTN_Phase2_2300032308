# REST API Documentation

All external requests go through the **Spring Cloud API Gateway** at `http://localhost:8080` (or `http://localhost:8090` when launched with `-GatewayPort 8090` if port `8080` is occupied on your machine).
Protected endpoints require the header: `Authorization: Bearer <JWT_TOKEN>`.

## Swagger / OpenAPI UIs (Direct Service Ports)
- Auth Service: `http://localhost:8081/api/auth/swagger-ui.html`
- Question Service: `http://localhost:8082/api/questions/swagger-ui.html`
- Exam Service: `http://localhost:8083/api/exams/swagger-ui.html`
- Assessment Service: `http://localhost:8084/api/attempts/swagger-ui.html`
- Result Service: `http://localhost:8085/api/results/swagger-ui.html`
- Notification Service: `http://localhost:8086/api/notifications/swagger-ui.html`

## Standard Response Envelope
```json
{
  "success": true,
  "message": "Success",
  "data": {},
  "timestamp": "2026-12-28T22:00:00"
}
```

## Endpoints Summary

### Auth & User Management (`auth-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a student account (returns JWT) |
| POST | `/api/auth/login` | Public | Login with email/password (returns JWT) |
| POST | `/api/auth/logout` | Authenticated | Logout & record audit event |
| GET | `/api/auth/me` | Authenticated | Fetch authenticated user profile |
| GET | `/api/users` | ADMIN | Search/filter all users (`role`, `active`, `q`) |
| POST | `/api/users` | ADMIN | Create Admin/Faculty/Student user |
| PUT | `/api/users/{id}` | ADMIN | Update user details |
| PATCH | `/api/users/{id}/status` | ADMIN | Activate/deactivate account |
| GET | `/api/admin/stats` | ADMIN | Real-time platform counts & recent logs |
| GET | `/api/admin/audit-logs` | ADMIN | Recent 30 platform audit log events |

### Question Bank (`question-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| GET | `/api/questions` | FACULTY / ADMIN | Search/filter (`q`, `subject`, `difficulty`, `type`) |
| GET | `/api/questions/subjects` | FACULTY / ADMIN | Distinct active subjects |
| GET | `/api/questions/stats` | FACULTY / ADMIN | Question count & subjects |
| GET | `/api/questions/{id}` | FACULTY / ADMIN | Get question details |
| POST | `/api/questions` | FACULTY / ADMIN | Create MCQ or programming question |
| PUT | `/api/questions/{id}` | FACULTY / ADMIN | Update question |
| DELETE | `/api/questions/{id}` | FACULTY / ADMIN | Soft-delete question |

### Examination Management (`exam-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| GET | `/api/exams` | ALL ROLES | Role-scoped list (Students see PUBLISHED only) |
| GET | `/api/exams/stats` | FACULTY / ADMIN | Total/published/draft/archived counts |
| GET | `/api/exams/{id}` | ALL ROLES | Exam detail (assigned questions hidden from students) |
| POST | `/api/exams` | FACULTY / ADMIN | Create draft exam |
| PUT | `/api/exams/{id}` | FACULTY / ADMIN | Update exam |
| DELETE | `/api/exams/{id}` | FACULTY / ADMIN | Delete DRAFT exam only |
| POST | `/api/exams/{id}/questions` | FACULTY / ADMIN | Assign questions & auto-sum `totalMarks` |
| POST | `/api/exams/{id}/publish` | FACULTY / ADMIN | Publish exam & emit `ExamPublishedEvent` |
| POST | `/api/exams/{id}/archive` | FACULTY / ADMIN | Archive exam |

### Online Examination & Auto-Evaluation (`assessment-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/attempts/start/{examId}` | STUDENT | Start or resume attempt (server validates window) |
| GET | `/api/attempts/my` | STUDENT | Student's attempt history |
| GET | `/api/attempts/{attemptId}` | OWNER / FACULTY / ADMIN | Session with server `remainingSeconds` (no correct answers!) |
| PUT | `/api/attempts/{attemptId}/answers` | STUDENT | Auto-save option/code/mark-for-review |
| POST | `/api/attempts/{attemptId}/submit` | STUDENT | Submit & auto-evaluate (blocks duplicates!) |
| GET | `/api/attempts/exam/{examId}` | FACULTY / ADMIN | Student submissions for an exam |

### Results & Analytics (`result-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| GET | `/api/results/my` | STUDENT | Student's result history |
| GET | `/api/results/{id}` | OWNER / FACULTY / ADMIN | Score + post-submit question-by-question review |
| GET | `/api/results/exam/{examId}` | FACULTY / ADMIN | Student-wise results for an exam |
| GET | `/api/results/exam/{examId}/analytics` | FACULTY / ADMIN | Highest/lowest/avg, pass%, score distribution |
| GET | `/api/results/platform-stats` | ADMIN | Platform-wide result summary |

### Notifications (`notification-service`)
| Method | Path | Access | Description |
|---|---|---|---|
| GET | `/api/notifications` | Authenticated | List user's latest 50 notifications |
| GET | `/api/notifications/unread-count` | Authenticated | Unread badge count |
| PATCH | `/api/notifications/{id}/read` | Authenticated | Mark single notification read |
| POST | `/api/notifications/read-all` | Authenticated | Mark all notifications read |
| POST | `/api/notifications/remind/{examId}` | FACULTY / ADMIN | Send schedule reminder to active students |

> **Security Note:** Internal endpoints (`/internal/**`) require a matching `X-Internal-Service-Key` header granting `ROLE_INTERNAL`. They are never exposed to student or public JWT callers.
