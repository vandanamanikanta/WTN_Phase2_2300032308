package com.exam.notification.client;

import com.exam.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

public class NotificationClients {
    @FeignClient(name = "auth-service", url = "${app.services.auth-url}")
    public interface AuthClient {
        @GetMapping("/api/users/internal/students/ids")
        ApiResponse<List<Long>> getActiveStudentIds(
                @RequestHeader("X-Internal-Service-Key") String internalKey);
    }

    @FeignClient(name = "exam-service", url = "${app.services.exam-url}")
    public interface ExamClient {
        @GetMapping("/api/exams/internal/{id}")
        ApiResponse<Map<String, Object>> getExamInternal(
                @RequestHeader("X-Internal-Service-Key") String internalKey,
                @PathVariable("id") Long id);
    }
}
