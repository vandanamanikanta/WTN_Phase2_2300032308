package com.exam.assessment.client;

import com.exam.assessment.dto.AssessmentDtos.*;
import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

public class ServiceClients {

    @FeignClient(name = "exam-service", url = "${app.services.exam-url}")
    public interface ExamClient {
        @GetMapping("/api/exams/internal/{id}")
        ApiResponse<InternalExamDto> getExamInternal(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("id") Long id);
    }

    @FeignClient(name = "question-service", url = "${app.services.question-url}")
    public interface QuestionClient {
        @PostMapping("/api/questions/internal/batch-student")
        ApiResponse<List<FullQuestionDto>> getStudentQuestions(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody BatchIdsRequest request);

        @PostMapping("/api/questions/internal/batch")
        ApiResponse<List<FullQuestionDto>> getFullQuestions(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody BatchIdsRequest request);
    }

    @FeignClient(name = "result-service", url = "${app.services.result-url}")
    public interface ResultClient {
        @PostMapping("/api/results/internal")
        ApiResponse<ResultIdResponse> saveResult(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody CreateResultRequest request);
    }

    @FeignClient(name = "notification-service", url = "${app.services.notification-url}")
    public interface NotificationClient {
        @PostMapping("/api/notifications/internal/exam-submitted")
        ApiResponse<Void> notifySubmitted(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody ExamSubmittedEvent event);

        @PostMapping("/api/notifications/internal/result-generated")
        ApiResponse<Void> notifyResult(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody ResultGeneratedEvent event);
    }

    @FeignClient(name = "auth-service", url = "${app.services.auth-url}")
    public interface AuthClient {
        @GetMapping("/api/users/internal/basic/{id}")
        ApiResponse<UserBasicDto> getUserBasic(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("id") Long id);

        @PostMapping("/api/admin/internal/audit")
        ApiResponse<Void> recordAudit(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @RequestBody Map<String, Object> payload);
    }
}
