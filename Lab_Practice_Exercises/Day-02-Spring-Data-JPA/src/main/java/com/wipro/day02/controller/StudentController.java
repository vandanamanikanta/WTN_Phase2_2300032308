package com.wipro.day02.controller;

import com.wipro.day02.entity.Student;
import com.wipro.day02.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveStudent(student));
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAll() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return service.getStudentById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Student not found with ID: " + id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Student student) {
        return service.updateStudent(id, student)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Student not found with ID: " + id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        if (!service.deleteStudent(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Student not found with ID: " + id));
        }
        return ResponseEntity.ok(Map.of("message", "Student deleted with ID: " + id));
    }

    @GetMapping("/department/{dept}")
    public List<Student> byDepartment(@PathVariable String dept) {
        return service.getByDepartment(dept);
    }

    @GetMapping("/name/{name}")
    public List<Student> byName(@PathVariable String name) {
        return service.getByStudentName(name);
    }

    @GetMapping("/marks-greater-than/{marks}")
    public List<Student> byMarksGreaterThan(@PathVariable double marks) {
        return service.getByMarksGreaterThan(marks);
    }
}
