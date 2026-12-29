package com.wipro.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
@EnableFeignClients
public class StudentEurekaApplication {
    public static void main(String[] args) { SpringApplication.run(StudentEurekaApplication.class, args); }
}

@FeignClient(name = "course-service")
interface CourseClient {
    @GetMapping("/api/courses")
    List<Map<String, Object>> getAllCourses();
}

@RestController
@RequestMapping("/api/students")
class StudentController {
    private final CourseClient courseClient;
    StudentController(CourseClient courseClient) { this.courseClient = courseClient; }

    @GetMapping
    List<Map<String, Object>> all() {
        return List.of(
                Map.of("studentId", 1, "studentName", "Aarav Patel", "department", "CSE"),
                Map.of("studentId", 2, "studentName", "Diya Nair", "department", "ECE")
        );
    }

    @GetMapping("/with-courses")
    Map<String, Object> withCourses() {
        return Map.of("students", all(), "coursesFromFeign", courseClient.getAllCourses());
    }
}
