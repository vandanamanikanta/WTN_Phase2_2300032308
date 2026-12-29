package com.wipro.day01.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crudOperationsWorkInMemory() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Aarav Patel"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Kiran Rao","department":"IT","email":"kiran@college.edu","marks":88.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(3));

        mockMvc.perform(put("/students/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Kiran Rao","department":"IT","email":"kiran@college.edu","marks":93.0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(93.0));

        mockMvc.perform(delete("/students/3"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }
}
