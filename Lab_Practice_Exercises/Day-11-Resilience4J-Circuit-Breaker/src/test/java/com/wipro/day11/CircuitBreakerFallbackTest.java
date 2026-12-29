package com.wipro.day11;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CircuitBreakerFallbackTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void returnsFallbackWhenCourseServiceIsUnavailable() throws Exception {
        mockMvc.perform(get("/api/students/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.courses[0].courseCode").value("CACHE-101"));

        mockMvc.perform(get("/api/students/cb-state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreaker").value("courseServiceCB"));
    }
}
