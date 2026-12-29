# Day 13 – GenAI Exception Debugging & Service Review

## Exercise 2: Explaining & Debugging Common Spring Boot Exceptions

### Case A: `LazyInitializationException: could not initialize proxy – no Session`
- **Cause:** Accessing a LAZY JPA relationship (`@OneToMany` / `@ManyToMany`) outside a `@Transactional` boundary (e.g., during JSON serialization in the controller).
- **Fix:** Add `@Transactional(readOnly = true)` on the service method, map entities to DTOs inside the service, or use `JOIN FETCH` in JPQL.

### Case B: `HttpMessageNotReadableException: JSON parse error`
- **Cause:** Missing no-arg constructor on model/DTO, invalid JSON syntax, or mismatched data type (e.g., passing `"abc"` for `marks`).
- **Fix:** Ensure every model has a public default constructor, validate JSON payloads, and handle `HttpMessageNotReadableException` inside `@ControllerAdvice`.

---

## Exercise 4: Service Class Code Review (Before vs After)

### Before (Issues)
- Field injection (`@Autowired private StudentRepository repo;`) — harder to unit test.
- Returning `null` when student is missing — causes `NullPointerException` (`500`).
- No marks validation or duplicate check.

### After (Improved — matches Days 04 & 05)
```java
@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) { // Constructor injection
        this.repository = repository;
    }

    public Student create(Student s) {
        if (repository.existsByEmailIgnoreCase(s.getEmail())) {
            throw new DuplicateStudentException("Email already registered: " + s.getEmail());
        }
        if (s.getMarks() < 0 || s.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100");
        }
        return repository.save(s);
    }
}
```
Improvements: testability via constructor injection, explicit domain exceptions instead of `null`, input validation, and clear HTTP status mapping via `@ControllerAdvice`.
