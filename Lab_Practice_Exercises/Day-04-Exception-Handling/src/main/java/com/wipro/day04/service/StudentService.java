package com.wipro.day04.service;

import com.wipro.day04.entity.Student;
import com.wipro.day04.exception.DuplicateStudentException;
import com.wipro.day04.exception.InvalidMarksException;
import com.wipro.day04.exception.StudentNotFoundException;
import com.wipro.day04.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student create(Student student) {
        if (repository.existsByEmailIgnoreCase(student.getEmail())) {
            throw new DuplicateStudentException("Student already exists with email: " + student.getEmail());
        }
        validateMarks(student.getMarks());
        return repository.save(student);
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
    }

    public Student updateMarks(Long id, double marks) {
        validateMarks(marks);
        Student s = getById(id);
        s.setMarks(marks);
        return repository.save(s);
    }

    public void delete(Long id) {
        Student s = getById(id);
        repository.delete(s);
    }

    private void validateMarks(Double marks) {
        if (marks == null || marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100. Received: " + marks);
        }
    }
}
