package com.wipro.day02.repository;

import com.wipro.day02.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @Test
    void crudAndDerivedQueriesWork() {
        Student s1 = repository.save(new Student("Aarav", "CSE", "aarav@d2.edu", 88.0));
        repository.save(new Student("Diya", "ECE", "diya@d2.edu", 72.5));
        repository.save(new Student("Rohan", "CSE", "rohan@d2.edu", 95.0));

        assertEquals(3, repository.findAll().size());
        assertTrue(repository.findById(s1.getStudentId()).isPresent());
        assertEquals(2, repository.findByDepartment("CSE").size());
        assertEquals(1, repository.findByStudentName("Diya").size());
        assertEquals(2, repository.findByMarksGreaterThan(80.0).size());

        repository.deleteById(s1.getStudentId());
        List<Student> remaining = repository.findAll();
        assertEquals(2, remaining.size());
    }
}
