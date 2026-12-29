package com.wipro.day03.repository;

import com.wipro.day03.entity.Address;
import com.wipro.day03.entity.Course;
import com.wipro.day03.entity.Department;
import com.wipro.day03.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class StudentAdvancedRepositoryTest {

    @Autowired private StudentRepository studentRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;

    @Test
    void paginationSortingRelationshipsAndJpqlWork() {
        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Course java = courseRepository.save(new Course("Java Full Stack", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));

        Student s1 = new Student("Aarav", "a@adv.edu", 88.0,
                new Address("St 1", "Hyd", "TS", "500001"), cse);
        s1.setCourses(Set.of(java, dbms));
        Student s2 = new Student("Diya", "d@adv.edu", 95.0,
                new Address("St 2", "Blr", "KA", "560001"), ece);
        s2.setCourses(Set.of(dbms));
        Student s3 = new Student("Rohan", "r@adv.edu", 72.0,
                new Address("St 3", "Pune", "MH", "411004"), cse);
        s3.setCourses(Set.of(java));
        studentRepository.saveAll(List.of(s1, s2, s3));

        // Pagination + Sorting
        Page<Student> page0 = studentRepository.findAll(PageRequest.of(0, 2, Sort.by("marks").descending()));
        assertEquals(2, page0.getContent().size());
        assertEquals("Diya", page0.getContent().get(0).getStudentName());

        // Department filter with Pageable
        Page<Student> csePage = studentRepository.findByDepartment_NameIgnoreCase("CSE", PageRequest.of(0, 5));
        assertEquals(2, csePage.getTotalElements());

        // Verify One-to-One, One-to-Many/Many-to-One, Many-to-Many
        Student loaded = studentRepository.findById(s1.getStudentId()).orElseThrow();
        assertEquals("Hyd", loaded.getAddress().getCity());
        assertEquals("CSE", loaded.getDepartment().getName());
        assertEquals(2, loaded.getCourses().size());

        // Custom JPQL Queries
        assertEquals(2, studentRepository.findTopScorers(80.0).size());
        assertEquals(2, studentRepository.findStudentsByDepartmentJpql("CSE").size());
        assertEquals(2, studentRepository.findStudentsEnrolledInCourse("Java Full Stack").size());
        assertEquals(2, studentRepository.countStudentsByDepartment().size());
    }
}
