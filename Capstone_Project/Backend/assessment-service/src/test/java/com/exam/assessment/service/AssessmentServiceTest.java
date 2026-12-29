package com.exam.assessment.service;

import com.exam.assessment.client.ServiceClients.*;
import com.exam.assessment.dto.AssessmentDtos.*;
import com.exam.assessment.entity.ExamAttempt;
import com.exam.assessment.entity.StudentAnswer;
import com.exam.assessment.repository.ExamAttemptRepository;
import com.exam.common.dto.ApiResponse;
import com.exam.common.exception.ConflictException;
import com.exam.common.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceTest {

    @Mock private ExamAttemptRepository attemptRepository;
    @Mock private ExamClient examClient;
    @Mock private QuestionClient questionClient;
    @Mock private ResultClient resultClient;
    @Mock private AuthClient authClient;
    @Mock private AssessmentEventPublisher eventPublisher;

    private AssessmentService service;
    private final UserPrincipal student = new UserPrincipal(10L, "s@test.com", "Student", "ROLE_STUDENT");

    @BeforeEach
    void setUp() {
        service = new AssessmentService(attemptRepository, examClient, questionClient, resultClient, authClient, eventPublisher);
        ReflectionTestUtils.setField(service, "internalKey", "test-key");
    }

    @Test
    void submitEvaluatesMcqMarksAndCalculatesPassStatus() {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setId(100L);
        attempt.setExamId(1L);
        attempt.setStudentId(student.id());
        attempt.setStartedAt(LocalDateTime.now().minusMinutes(5));
        attempt.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        attempt.setStatus(ExamAttempt.AttemptStatus.IN_PROGRESS);

        StudentAnswer a1 = new StudentAnswer();
        a1.setAttempt(attempt);
        a1.setQuestionId(11L);
        a1.setSelectedOptionKey("B"); // correct
        StudentAnswer a2 = new StudentAnswer();
        a2.setAttempt(attempt);
        a2.setQuestionId(12L);
        a2.setSelectedOptionKey("A"); // wrong (correct is C)
        attempt.getAnswers().addAll(List.of(a1, a2));

        InternalExamDto exam = new InternalExamDto(
                1L, "DSA Test", "Desc", "CS", 20,
                BigDecimal.valueOf(5), BigDecimal.valueOf(40),
                LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1),
                "PUBLISHED", "Rules", 2L,
                List.of(new AssignQuestionItem(11L, 1, null), new AssignQuestionItem(12L, 2, null))
        );

        FullQuestionDto q1 = new FullQuestionDto(11L, "Q1", "CS", "Trees", "EASY", "MCQ",
                BigDecimal.valueOf(3), "B", null, null, null, null, List.of());
        FullQuestionDto q2 = new FullQuestionDto(12L, "Q2", "CS", "Graphs", "MEDIUM", "MCQ",
                BigDecimal.valueOf(2), "C", null, null, null, null, List.of());

        when(attemptRepository.findById(100L)).thenReturn(Optional.of(attempt));
        when(examClient.getExamInternal("test-key", 1L)).thenReturn(ApiResponse.ok(exam));
        when(questionClient.getFullQuestions(eq("test-key"), any(BatchIdsRequest.class)))
                .thenReturn(ApiResponse.ok(List.of(q1, q2)));
        when(resultClient.saveResult(eq("test-key"), any(CreateResultRequest.class)))
                .thenReturn(ApiResponse.ok(new ResultIdResponse(77L, "PASS",
                        BigDecimal.valueOf(3), BigDecimal.valueOf(5), new BigDecimal("60.00"))));

        SubmitResponseDto res = service.submit(100L, new SubmitAttemptRequest(false), student);
        assertEquals(77L, res.resultId());
        assertEquals(new BigDecimal("3"), res.obtainedMarks());
        assertEquals(new BigDecimal("5"), res.totalMarks());
        assertEquals(new BigDecimal("60.00"), res.percentage());
        assertEquals("PASS", res.resultStatus());
        assertEquals("SUBMITTED", res.status());
        assertTrue(a1.getIsCorrect());
        assertFalse(a2.getIsCorrect());
    }

    @Test
    void duplicateSubmissionThrowsConflict() {
        ExamAttempt submitted = new ExamAttempt();
        submitted.setId(101L);
        submitted.setExamId(1L);
        submitted.setStudentId(student.id());
        submitted.setStatus(ExamAttempt.AttemptStatus.SUBMITTED);

        when(attemptRepository.findById(101L)).thenReturn(Optional.of(submitted));
        assertThrows(ConflictException.class,
                () -> service.submit(101L, new SubmitAttemptRequest(false), student));
    }

    @Test
    void expiredAttemptAutoSubmitsOnFinalSubmit() {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setId(102L);
        attempt.setExamId(1L);
        attempt.setStudentId(student.id());
        attempt.setStartedAt(LocalDateTime.now().minusMinutes(30));
        attempt.setExpiresAt(LocalDateTime.now().minusMinutes(2)); // already expired!
        attempt.setStatus(ExamAttempt.AttemptStatus.IN_PROGRESS);

        InternalExamDto exam = new InternalExamDto(
                1L, "DSA Test", "Desc", "CS", 20,
                BigDecimal.valueOf(2), BigDecimal.valueOf(40),
                LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1),
                "PUBLISHED", "Rules", 2L,
                List.of(new AssignQuestionItem(11L, 1, null))
        );
        FullQuestionDto q1 = new FullQuestionDto(11L, "Q1", "CS", "Trees", "EASY", "MCQ",
                BigDecimal.valueOf(2), "B", null, null, null, null, List.of());

        when(attemptRepository.findById(102L)).thenReturn(Optional.of(attempt));
        when(examClient.getExamInternal("test-key", 1L)).thenReturn(ApiResponse.ok(exam));
        when(questionClient.getFullQuestions(eq("test-key"), any(BatchIdsRequest.class)))
                .thenReturn(ApiResponse.ok(List.of(q1)));
        when(resultClient.saveResult(eq("test-key"), any(CreateResultRequest.class)))
                .thenReturn(ApiResponse.ok(new ResultIdResponse(78L, "FAIL",
                        BigDecimal.ZERO, BigDecimal.valueOf(2), BigDecimal.ZERO)));

        SubmitResponseDto res = service.submit(102L, new SubmitAttemptRequest(false), student);
        assertTrue(res.autoSubmitted());
        assertEquals("AUTO_SUBMITTED", res.status());
        assertEquals("FAIL", res.resultStatus());
    }
}
