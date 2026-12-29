package com.wipro.day04;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationAndExceptionTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validationAndCustomExceptionsReturnCleanErrors() throws Exception {
        // 1. Valid request -> 201
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ananya","department":"CSE","email":"ananya@d4.edu","marks":89.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Ananya"));

        // 2. Duplicate email -> 409 Conflict (DuplicateStudentException)
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ananya Dup","department":"CSE","email":"ananya@d4.edu","marks":75}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("already exists")));

        // 3. Blank name -> 400 Bad Request (@Valid)
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"","department":"CSE","email":"bad1@d4.edu","marks":70}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName").value("Student name cannot be empty"));

        // 4. Invalid email -> 400 Bad Request (@Valid)
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ravi","department":"CSE","email":"not-an-email","marks":70}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be a valid address"));

        // 5. Marks > 100 -> 400 Bad Request (@Valid)
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ravi","department":"CSE","email":"ravi@d4.edu","marks":150}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.marks").value("Marks must be between 0 and 100"));

        // 6. InvalidMarksException via PATCH /students/1/marks?marks=-5 -> 400
        mockMvc.perform(patch("/students/1/marks").param("marks", "-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("between 0 and 100")));

        // 7. StudentNotFoundException -> 404
        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with ID: 999"));
    }
}
