package com.wipro.marks;

import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@SpringBootApplication
public class MarksServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MarksServiceApplication.class, args); }
    @Bean RestTemplate restTemplate() { return new RestTemplate(); }
}

@Entity @Table(name = "marks")
class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long studentId;
    private Long courseId;
    private double score;
    public Marks() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; } public void setStudentId(Long s) { this.studentId = s; }
    public Long getCourseId() { return courseId; } public void setCourseId(Long c) { this.courseId = c; }
    public double getScore() { return score; } public void setScore(double score) { this.score = score; }
}

interface MarksRepository extends JpaRepository<Marks, Long> {
    List<Marks> findByStudentId(Long studentId);
}

@RestController @RequestMapping("/api/marks")
class MarksController {
    private final MarksRepository repo;
    private final RestTemplate restTemplate;
    @Value("${student.service.url}") private String studentUrl;
    @Value("${course.service.url}") private String courseUrl;

    MarksController(MarksRepository repo, RestTemplate restTemplate) {
        this.repo = repo; this.restTemplate = restTemplate;
    }

    @GetMapping List<Marks> all() { return repo.findAll(); }
    @GetMapping("/student/{studentId}") List<Marks> byStudent(@PathVariable Long studentId) { return repo.findByStudentId(studentId); }
    @PostMapping ResponseEntity<Marks> create(@RequestBody Marks m) { return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(m)); }

    @GetMapping("/student/{studentId}/report")
    Map<String, Object> report(@PathVariable Long studentId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("student", safeGet(studentUrl + "/api/students/" + studentId));
        out.put("marks", repo.findByStudentId(studentId));
        out.put("courses", safeGet(courseUrl + "/api/courses"));
        return out;
    }

    private Object safeGet(String url) {
        try { return restTemplate.getForObject(url, Object.class); }
        catch (Exception e) { return Map.of("unavailable", url); }
    }
}
