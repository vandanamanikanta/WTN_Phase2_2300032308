package com.wipro.day07.department;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity @Table(name = "departments")
class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String name;
    private String hodName;
    public Department() {}
    public Department(String name, String hodName) { this.name = name; this.hodName = hodName; }
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getHodName() { return hodName; } public void setHodName(String hodName) { this.hodName = hodName; }
}

interface DepartmentRepository extends JpaRepository<Department, Long> {}

@RestController @RequestMapping("/api/departments")
class DepartmentController {
    private final DepartmentRepository repo;
    DepartmentController(DepartmentRepository repo) { this.repo = repo; }
    @GetMapping List<Department> all() { return repo.findAll(); }
    @PostMapping Department create(@RequestBody Department d) { return repo.save(d); }
}
