package com.wipro.student;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) { SpringApplication.run(StudentServiceApplication.class, args); }
}

@Entity @Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long studentId;
    private String studentName;
    private String department;
    private String email;
    public Student() {}
    public Student(String studentName, String department, String email) {
        this.studentName = studentName; this.department = department; this.email = email;
    }
    public Long getStudentId() { return studentId; } public void setStudentId(Long id) { this.studentId = id; }
    public String getStudentName() { return studentName; } public void setStudentName(String n) { this.studentName = n; }
    public String getDepartment() { return department; } public void setDepartment(String d) { this.department = d; }
    public String getEmail() { return email; } public void setEmail(String e) { this.email = e; }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

@RestController @RequestMapping("/api/students")
class StudentController {
    private final StudentRepository repo;
    StudentController(StudentRepository repo) { this.repo = repo; }
    @GetMapping List<Student> all() { return repo.findAll(); }
    @GetMapping("/{id}") ResponseEntity<Student> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping ResponseEntity<Student> create(@RequestBody Student s) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
    }
}
