package com.wipro.day07.student;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity @Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long studentId;
    private String studentName;
    private String email;
    private Long departmentId;
    public Student() {}
    public Long getStudentId() { return studentId; } public void setStudentId(Long id) { this.studentId = id; }
    public String getStudentName() { return studentName; } public void setStudentName(String n) { this.studentName = n; }
    public String getEmail() { return email; } public void setEmail(String e) { this.email = e; }
    public Long getDepartmentId() { return departmentId; } public void setDepartmentId(Long d) { this.departmentId = d; }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

@RestController @RequestMapping("/api/students")
class StudentController {
    private final StudentRepository repo;
    StudentController(StudentRepository repo) { this.repo = repo; }
    @GetMapping List<Student> all() { return repo.findAll(); }
    @PostMapping Student create(@RequestBody Student s) { return repo.save(s); }
}
