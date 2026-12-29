package com.wipro.day12;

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
class KafkaEventFlowTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void studentRegistrationEventIsPublishedAndConsumed() throws Exception {
        mockMvc.perform(post("/api/events/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentId":101,"studentName":"Aarav","department":"CSE","email":"a@k.edu"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("student-events"))
                .andExpect(jsonPath("$.event.studentName").value("Aarav"));

        mockMvc.perform(get("/api/events/marks-received"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(101));
    }
}
