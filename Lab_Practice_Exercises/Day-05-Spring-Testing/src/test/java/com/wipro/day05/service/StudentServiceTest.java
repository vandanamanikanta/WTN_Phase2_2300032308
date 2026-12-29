package com.wipro.day05.service;

import com.wipro.day05.entity.Student;
import com.wipro.day05.exception.StudentNotFoundException;
import com.wipro.day05.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testCreateStudent() {
        Student input = new Student(null, "Aarav Patel", "CSE", "aarav@d5.edu", 88.0);
        Student saved = new Student(1L, "Aarav Patel", "CSE", "aarav@d5.edu", 88.0);

        when(studentRepository.save(input)).thenReturn(saved);

        Student result = studentService.createStudent(input);

        assertNotNull(result.getStudentId());
        assertEquals("Aarav Patel", result.getStudentName());
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    void testGetStudentById_Found() {
        Student student = new Student(1L, "Diya Nair", "ECE", "diya@d5.edu", 92.5);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student found = studentService.getStudentById(1L);

        assertEquals("Diya Nair", found.getStudentName());
        assertEquals(92.5, found.getMarks());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetStudentById_NotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));
        verify(studentRepository, times(1)).findById(99L);
    }

    @Test
    void testDeleteStudent() {
        Student student = new Student(1L, "Rohan", "IT", "rohan@d5.edu", 79.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, times(1)).delete(student);
    }
}
