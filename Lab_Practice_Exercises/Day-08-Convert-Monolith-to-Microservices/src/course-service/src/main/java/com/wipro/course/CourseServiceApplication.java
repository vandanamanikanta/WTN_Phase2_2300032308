package com.wipro.course;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class CourseServiceApplication {
    public static void main(String[] args) { SpringApplication.run(CourseServiceApplication.class, args); }
}

@Entity @Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long courseId;
    private String courseCode;
    private String courseName;
    private int credits;
    public Course() {}
    public Long getCourseId() { return courseId; } public void setCourseId(Long id) { this.courseId = id; }
    public String getCourseCode() { return courseCode; } public void setCourseCode(String c) { this.courseCode = c; }
    public String getCourseName() { return courseName; } public void setCourseName(String n) { this.courseName = n; }
    public int getCredits() { return credits; } public void setCredits(int credits) { this.credits = credits; }
}

interface CourseRepository extends JpaRepository<Course, Long> {}

@RestController @RequestMapping("/api/courses")
class CourseController {
    private final CourseRepository repo;
    CourseController(CourseRepository repo) { this.repo = repo; }
    @GetMapping List<Course> all() { return repo.findAll(); }
    @GetMapping("/{id}") ResponseEntity<Course> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping ResponseEntity<Course> create(@RequestBody Course c) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(c));
    }
}
