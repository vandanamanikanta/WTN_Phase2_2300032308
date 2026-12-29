package com.exam.result.service;

import com.exam.common.exception.ForbiddenException;
import com.exam.common.security.UserPrincipal;
import com.exam.result.client.ResultClients.*;
import com.exam.result.dto.ResultDtos.*;
import com.exam.result.entity.Result;
import com.exam.result.repository.ResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock private ResultRepository resultRepository;
    @Mock private ExamClient examClient;
    @Mock private QuestionClient questionClient;
    @Mock private AssessmentClient assessmentClient;
    @Mock private AuthClient authClient;

    private ResultService resultService;

    @BeforeEach
    void setUp() {
        resultService = new ResultService(resultRepository, examClient, questionClient, assessmentClient, authClient);
    }

    @Test
    void saveInternalIsIdempotentForDuplicateAttempt() {
        Result existing = new Result();
        existing.setId(55L);
        existing.setAttemptId(100L);
        existing.setStatus(Result.ResultStatus.PASS);
        existing.setObtainedMarks(BigDecimal.valueOf(8));
        existing.setTotalMarks(BigDecimal.valueOf(10));
        existing.setPercentage(BigDecimal.valueOf(80));
        existing.setPassingPercentage(BigDecimal.valueOf(40));

        when(resultRepository.findByAttemptId(100L)).thenReturn(Optional.of(existing));

        CreateResultRequest req = new CreateResultRequest(
                100L, 1L, 10L, 5, 5, 4, 1,
                BigDecimal.valueOf(10), BigDecimal.valueOf(8), BigDecimal.valueOf(80),
                BigDecimal.valueOf(40), "PASS", LocalDateTime.now()
        );
        ResultDto dto = resultService.saveInternal(req);
        assertEquals(55L, dto.id());
    }

    @Test
    void studentCannotAccessAnotherStudentsResult() {
        Result r = new Result();
        r.setId(55L);
        r.setExamId(1L);
        r.setStudentId(10L);
        r.setStatus(Result.ResultStatus.PASS);

        when(resultRepository.findById(55L)).thenReturn(Optional.of(r));
        UserPrincipal otherStudent = new UserPrincipal(99L, "other@test.com", "Other", "ROLE_STUDENT");

        assertThrows(ForbiddenException.class, () -> resultService.getById(55L, otherStudent));
    }

    @Test
    void analyticsComputesPassPercentageAndDistribution() {
        Result r1 = makeResult(1L, 90, 9, 10, Result.ResultStatus.PASS);
        Result r2 = makeResult(2L, 30, 3, 10, Result.ResultStatus.FAIL);
        when(resultRepository.findByExamIdOrderByPercentageDesc(1L)).thenReturn(List.of(r1, r2));

        UserPrincipal admin = new UserPrincipal(1L, "admin@test.com", "Admin", "ROLE_ADMIN");
        ExamAnalyticsDto dto = resultService.getExamAnalytics(1L, admin);
        assertEquals(2, dto.totalSubmissions());
        assertEquals(1, dto.passCount());
        assertEquals(1, dto.failCount());
        assertEquals(50.0, dto.passPercentage());
        assertEquals(0, BigDecimal.valueOf(9).compareTo(dto.highestMarks()));
        assertEquals(0, BigDecimal.valueOf(3).compareTo(dto.lowestMarks()));
    }

    private Result makeResult(Long id, double pct, double obtained, double total, Result.ResultStatus status) {
        Result r = new Result();
        r.setId(id);
        r.setExamId(1L);
        r.setStudentId(id + 10);
        r.setPercentage(BigDecimal.valueOf(pct));
        r.setObtainedMarks(BigDecimal.valueOf(obtained));
        r.setTotalMarks(BigDecimal.valueOf(total));
        r.setPassingPercentage(BigDecimal.valueOf(40));
        r.setStatus(status);
        r.setEvaluatedAt(LocalDateTime.now());
        return r;
    }
}
