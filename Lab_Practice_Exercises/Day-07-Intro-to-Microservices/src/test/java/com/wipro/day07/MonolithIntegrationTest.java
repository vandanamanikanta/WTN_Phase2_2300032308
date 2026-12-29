package com.wipro.day07;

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
class MonolithIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void allFourModulesWorkInSingleDeployableUnit() throws Exception {
        mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"CSE","hodName":"Dr. Rao"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("CSE"));

        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseCode":"CS101","courseName":"Java","credits":4}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.courseName").value("Java"));

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Aarav","email":"a@m.edu","departmentId":1}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.studentName").value("Aarav"));

        mockMvc.perform(post("/api/marks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentId":1,"courseId":1,"score":91.5}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.score").value(91.5));
    }
}
