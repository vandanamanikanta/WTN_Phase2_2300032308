package com.wipro.day06.controller;

import com.wipro.day06.model.Student;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
@Tag(name = "Student API", description = "CRUD operations for Student Management documented with OpenAPI 3")
public class StudentController {

    private final List<Student> students = new ArrayList<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public StudentController() {
        students.add(new Student(idGen.getAndIncrement(), "Aarav Patel", "CSE", "aarav@college.edu", 86.5));
        students.add(new Student(idGen.getAndIncrement(), "Diya Nair", "ECE", "diya@college.edu", 92.0));
    }

    @GetMapping
    @Operation(summary = "Get all students", description = "Returns the complete list of students")
    @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    public List<Student> getAll() {
        return students;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID", description = "Retrieves a single student record by its unique ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = Student.class))),
            @ApiResponse(responseCode = "404", description = "Student not found", content = @Content)
    })
    public ResponseEntity<?> getById(
            @Parameter(description = "Unique student ID", example = "1") @PathVariable Long id) {
        return students.stream().filter(s -> s.getStudentId().equals(id)).findFirst()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Student not found: " + id)));
    }

    @PostMapping
    @Operation(summary = "Create a new student", description = "Validates input and adds a new student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    })
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        student.setStudentId(idGen.getAndIncrement());
        students.add(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing student", description = "Updates fields of an existing student by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "404", description = "Student not found", content = @Content)
    })
    public ResponseEntity<?> update(
            @Parameter(description = "Student ID to update", example = "1") @PathVariable Long id,
            @Valid @RequestBody Student req) {
        for (Student s : students) {
            if (s.getStudentId().equals(id)) {
                s.setStudentName(req.getStudentName());
                s.setDepartment(req.getDepartment());
                s.setEmail(req.getEmail());
                s.setMarks(req.getMarks());
                return ResponseEntity.ok(s);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Student not found: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete student by ID", description = "Deletes a student record from memory")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found", content = @Content)
    })
    public ResponseEntity<Map<String, String>> delete(
            @Parameter(description = "Student ID to delete", example = "1") @PathVariable Long id) {
        boolean removed = students.removeIf(s -> s.getStudentId().equals(id));
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Student not found: " + id));
        }
        return ResponseEntity.ok(Map.of("message", "Deleted student ID: " + id));
    }
}
