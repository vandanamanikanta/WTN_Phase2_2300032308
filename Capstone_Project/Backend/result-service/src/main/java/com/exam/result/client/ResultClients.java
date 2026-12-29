package com.exam.result.client;

import com.exam.common.dto.ApiResponse;
import com.exam.result.dto.ResultDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public class ResultClients {
    @FeignClient(name = "exam-service", url = "${app.services.exam-url}")
    public interface ExamClient {
        @GetMapping("/api/exams/internal/{id}")
        ApiResponse<InternalExamDto> getExamInternal(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("id") Long id);
    }

    @FeignClient(name = "question-service", url = "${app.services.question-url}")
    public interface QuestionClient {
        @PostMapping("/api/questions/internal/batch")
        ApiResponse<List<FullQuestionDto>> getFullQuestions(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody BatchIdsRequest request);
    }

    @FeignClient(name = "assessment-service", url = "${app.services.assessment-url}")
    public interface AssessmentClient {
        @GetMapping("/api/attempts/internal/{attemptId}/review")
        ApiResponse<List<SavedAnswerDto>> getAttemptReview(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("attemptId") Long attemptId);
    }

    @FeignClient(name = "auth-service", url = "${app.services.auth-url}")
    public interface AuthClient {
        @GetMapping("/api/users/internal/basic/{id}")
        ApiResponse<UserBasicDto> getUserBasic(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("id") Long id);
    }
}
