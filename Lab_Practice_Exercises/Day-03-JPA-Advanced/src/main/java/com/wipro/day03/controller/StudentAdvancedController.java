package com.wipro.day03.controller;

import com.wipro.day03.entity.Address;
import com.wipro.day03.entity.Course;
import com.wipro.day03.entity.Department;
import com.wipro.day03.entity.Student;
import com.wipro.day03.repository.CourseRepository;
import com.wipro.day03.repository.DepartmentRepository;
import com.wipro.day03.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/students")
public class StudentAdvancedController {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentAdvancedController(StudentRepository studentRepository,
                                     DepartmentRepository departmentRepository,
                                     CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // Create student with Address (1:1), Department (M:1), and Courses (M:M)
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Map<String, Object> payload) {
        String name = (String) payload.get("studentName");
        String email = (String) payload.get("email");
        double marks = ((Number) payload.get("marks")).doubleValue();
        String deptName = (String) payload.getOrDefault("department", "CSE");

        Department dept = departmentRepository.findByNameIgnoreCase(deptName)
                .orElseGet(() -> departmentRepository.save(new Department(deptName)));

        Address address = null;
        if (payload.get("address") instanceof Map<?, ?> addrMap) {
            address = new Address(
                    Objects.toString(addrMap.get("street"), ""),
                    Objects.toString(addrMap.get("city"), ""),
                    Objects.toString(addrMap.get("state"), ""),
                    Objects.toString(addrMap.get("pinCode"), "")
            );
        }

        Student student = new Student(name, email, marks, address, dept);

        if (payload.get("courses") instanceof List<?> courseNames) {
            for (Object item : courseNames) {
                String cName = String.valueOf(item);
                Course c = courseRepository.findByCourseNameIgnoreCase(cName)
                        .orElseGet(() -> courseRepository.save(new Course(cName, 4)));
                student.getCourses().add(c);
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(studentRepository.save(student));
    }

    // Pagination + Sorting (Exercise 1)
    @GetMapping("/paged")
    public Page<Student> getPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String department) {

        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (department != null && !department.isBlank()) {
            return studentRepository.findByDepartment_NameIgnoreCase(department, pageable);
        }
        return studentRepository.findAll(pageable);
    }

    @GetMapping("/sort/by-name")
    public List<Student> sortByName(@RequestParam(defaultValue = "asc") String dir) {
        Sort sort = "desc".equalsIgnoreCase(dir) ? Sort.by("studentName").descending() : Sort.by("studentName").ascending();
        return studentRepository.findAll(sort);
    }

    @GetMapping("/sort/by-marks")
    public List<Student> sortByMarks(@RequestParam(defaultValue = "desc") String dir) {
        Sort sort = "asc".equalsIgnoreCase(dir) ? Sort.by("marks").ascending() : Sort.by("marks").descending();
        return studentRepository.findAll(sort);
    }

    // Custom JPQL endpoints (Exercise 3)
    @GetMapping("/jpql/top-scorers")
    public List<Student> topScorers(@RequestParam(defaultValue = "80") double minMarks) {
        return studentRepository.findTopScorers(minMarks);
    }

    @GetMapping("/jpql/department/{dept}")
    public List<Student> byDepartmentJpql(@PathVariable String dept) {
        return studentRepository.findStudentsByDepartmentJpql(dept);
    }

    @GetMapping("/jpql/course/{course}")
    public List<Student> byCourseJpql(@PathVariable String course) {
        return studentRepository.findStudentsEnrolledInCourse(course);
    }

    @GetMapping("/jpql/count-by-department")
    public List<Map<String, Object>> countByDepartment() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : studentRepository.countStudentsByDepartment()) {
            result.add(Map.of("department", row[0], "count", row[1]));
        }
        return result;
    }

    @GetMapping("/departments")
    public List<Department> listDepartments() {
        return departmentRepository.findAll();
    }

    @GetMapping("/courses")
    public List<Course> listCourses() {
        return courseRepository.findAll();
    }
}
