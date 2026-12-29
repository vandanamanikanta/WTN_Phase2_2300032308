package com.wipro.day06;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openApiJsonExposesAllStudentEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Management REST API"))
                .andExpect(jsonPath("$.paths['/students'].get.summary").value("Get all students"))
                .andExpect(jsonPath("$.paths['/students'].post.summary").value("Create a new student"))
                .andExpect(jsonPath("$.paths['/students/{id}'].put.summary").value("Update an existing student"))
                .andExpect(jsonPath("$.paths['/students/{id}'].delete.summary").value("Delete student by ID"));
    }
}
