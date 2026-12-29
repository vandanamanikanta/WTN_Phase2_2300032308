package com.wipro.day05.controller;

import com.wipro.day05.entity.Student;
import com.wipro.day05.exception.StudentNotFoundException;
import com.wipro.day05.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void testGetAllStudents() throws Exception {
        List<Student> list = List.of(
                new Student(1L, "Aarav", "CSE", "a@d5.edu", 85.0),
                new Student(2L, "Diya", "ECE", "d@d5.edu", 90.0)
        );
        when(studentService.getAllStudents()).thenReturn(list);

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].studentName").value("Aarav"));
    }

    @Test
    void testGetStudentById_FoundAndNotFound() throws Exception {
        when(studentService.getStudentById(1L))
                .thenReturn(new Student(1L, "Aarav", "CSE", "a@d5.edu", 85.0));
        when(studentService.getStudentById(999L))
                .thenThrow(new StudentNotFoundException("Student not found with ID: 999"));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Aarav"));

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with ID: 999"));
    }

    @Test
    void testCreateStudent() throws Exception {
        Student created = new Student(3L, "Kiran", "IT", "k@d5.edu", 91.0);
        when(studentService.createStudent(any(Student.class))).thenReturn(created);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Kiran","department":"IT","email":"k@d5.edu","marks":91.0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(3))
                .andExpect(jsonPath("$.studentName").value("Kiran"));
    }

    @Test
    void testUpdateStudent() throws Exception {
        Student updated = new Student(1L, "Aarav Updated", "CSE", "a@d5.edu", 95.0);
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updated);

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Aarav Updated","department":"CSE","email":"a@d5.edu","marks":95.0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(95.0));
    }

    @Test
    void testDeleteStudent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Deleted student ID: 1"));
    }
}
