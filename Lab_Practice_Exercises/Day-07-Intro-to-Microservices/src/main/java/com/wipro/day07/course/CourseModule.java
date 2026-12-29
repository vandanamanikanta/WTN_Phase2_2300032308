package com.wipro.day07.course;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity @Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String courseCode;
    private String courseName;
    private int credits;
    public Course() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCourseCode() { return courseCode; } public void setCourseCode(String c) { this.courseCode = c; }
    public String getCourseName() { return courseName; } public void setCourseName(String c) { this.courseName = c; }
    public int getCredits() { return credits; } public void setCredits(int credits) { this.credits = credits; }
}

interface CourseRepository extends JpaRepository<Course, Long> {}

@RestController @RequestMapping("/api/courses")
class CourseController {
    private final CourseRepository repo;
    CourseController(CourseRepository repo) { this.repo = repo; }
    @GetMapping List<Course> all() { return repo.findAll(); }
    @PostMapping Course create(@RequestBody Course c) { return repo.save(c); }
}
