package com.exam.exam.service;

import com.exam.common.exception.BadRequestException;
import com.exam.common.security.UserPrincipal;
import com.exam.exam.client.AuthAuditClient;
import com.exam.exam.client.QuestionClient;
import com.exam.exam.dto.ExamDtos.*;
import com.exam.exam.entity.Exam;
import com.exam.exam.repository.ExamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExamServiceTest {

    @Mock private ExamRepository examRepository;
    @Mock private QuestionClient questionClient;
    @Mock private AuthAuditClient authAuditClient;
    @Mock private ExamEventPublisher eventPublisher;

    private ExamService examService;
    private final UserPrincipal faculty = new UserPrincipal(2L, "f@test.com", "Faculty", "ROLE_FACULTY");

    @BeforeEach
    void setUp() {
        examService = new ExamService(examRepository, questionClient, authAuditClient, eventPublisher);
    }

    @Test
    void createDraftExamSucceeds() {
        when(examRepository.save(any(Exam.class))).thenAnswer(inv -> {
            Exam e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        ExamRequest req = new ExamRequest(
                "Java Midterm", "Core Java exam", "Java", 30, BigDecimal.valueOf(40),
                LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(3), "Be honest"
        );
        ExamDto dto = examService.create(req, faculty);
        assertEquals(1L, dto.id());
        assertEquals("DRAFT", dto.status());
    }

    @Test
    void publishWithoutQuestionsThrowsBadRequest() {
        Exam e = new Exam();
        e.setId(2L);
        e.setCreatedBy(faculty.id());
        e.setStatus(Exam.ExamStatus.DRAFT);
        e.setStartTime(LocalDateTime.now().plusHours(1));
        e.setEndTime(LocalDateTime.now().plusHours(2));
        when(examRepository.findById(2L)).thenReturn(Optional.of(e));

        assertThrows(BadRequestException.class, () -> examService.publish(2L, faculty));
    }

    @Test
    void deletePublishedExamThrowsBadRequest() {
        Exam e = new Exam();
        e.setId(3L);
        e.setCreatedBy(faculty.id());
        e.setStatus(Exam.ExamStatus.PUBLISHED);
        when(examRepository.findById(3L)).thenReturn(Optional.of(e));

        assertThrows(BadRequestException.class, () -> examService.delete(3L, faculty));
    }
}
