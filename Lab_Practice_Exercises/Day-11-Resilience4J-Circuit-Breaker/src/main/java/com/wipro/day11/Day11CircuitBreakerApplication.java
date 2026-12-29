package com.wipro.day11;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@SpringBootApplication
public class Day11CircuitBreakerApplication {
    public static void main(String[] args) { SpringApplication.run(Day11CircuitBreakerApplication.class, args); }
    @Bean RestTemplate restTemplate() { return new RestTemplate(); }
}

@RestController
@RequestMapping("/api/students")
class StudentCourseController {
    private final CircuitBreakerFactory<?, ?> cbFactory;
    private final CircuitBreakerRegistry registry;
    private final RestTemplate restTemplate;
    @Value("${course.service.url}") private String courseUrl;

    StudentCourseController(CircuitBreakerFactory<?, ?> cbFactory,
                            CircuitBreakerRegistry registry,
                            RestTemplate restTemplate) {
        this.cbFactory = cbFactory;
        this.registry = registry;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/courses")
    public Map<String, Object> fetchCoursesWithCircuitBreaker() {
        return cbFactory.create("courseServiceCB").run(
                () -> {
                    Object courses = restTemplate.getForObject(courseUrl + "/api/courses", Object.class);
                    return Map.of("source", "course-service", "state", getState(), "courses", courses != null ? courses : List.of());
                },
                throwable -> fallbackCourses(throwable)
        );
    }

    @GetMapping("/cb-state")
    public Map<String, String> cbState() {
        return Map.of("circuitBreaker", "courseServiceCB", "state", getState());
    }

    public Map<String, Object> fallbackCourses(Throwable t) {
        return Map.of(
                "source", "fallback",
                "state", getState(),
                "message", "Course Service is temporarily unavailable. Showing cached default courses.",
                "courses", List.of(Map.of("courseCode", "CACHE-101", "courseName", "Java Fundamentals (Fallback)")),
                "error", t.getClass().getSimpleName()
        );
    }

    private String getState() {
        return registry.circuitBreaker("courseServiceCB").getState().name();
    }
}
