# Day 13 – GenAI Generated REST API Test Cases (Sample Sheet)

| ID | Endpoint | Input | Expected Status | Verification |
|---|---|---|---|---|
| TC01 | `GET /students` | None | `200 OK` | Returns JSON array |
| TC02 | `GET /students/1` | Valid ID | `200 OK` | Returns matching student |
| TC03 | `GET /students/999` | Missing ID | `404 Not Found` | Structured `ErrorResponse` |
| TC04 | `POST /students` | Valid JSON | `201 Created` | Auto-generated `studentId` |
| TC05 | `POST /students` | Blank `studentName` | `400 Bad Request` | `fieldErrors.studentName` present |
| TC06 | `POST /students` | Invalid `email` | `400 Bad Request` | `fieldErrors.email` present |
| TC07 | `POST /students` | `marks: 150` | `400 Bad Request` | `fieldErrors.marks` present |
| TC08 | `POST /students` | Duplicate `email` | `409 Conflict` | `DuplicateStudentException` |
| TC09 | `PUT /students/1` | Updated marks | `200 OK` | Updated value returned |
| TC10 | `DELETE /students/1` | Valid ID | `200 OK` | Record removed from store |
