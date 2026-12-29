package com.exam.exam.client;

import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamPublishedEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "notification-service", url = "${app.services.notification-url}")
public interface NotificationClient {
    @PostMapping("/api/notifications/internal/exam-published")
    ApiResponse<Void> notifyExamPublished(
            @RequestHeader("X-Internal-Service-Key") String internalKey,
            @RequestBody ExamPublishedEvent event);
}
