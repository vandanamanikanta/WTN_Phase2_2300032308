package com.wipro.day07.marks;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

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
    MarksController(MarksRepository repo) { this.repo = repo; }
    @GetMapping List<Marks> all() { return repo.findAll(); }
    @GetMapping("/student/{studentId}") List<Marks> byStudent(@PathVariable Long studentId) { return repo.findByStudentId(studentId); }
    @PostMapping Marks create(@RequestBody Marks m) { return repo.save(m); }
}
