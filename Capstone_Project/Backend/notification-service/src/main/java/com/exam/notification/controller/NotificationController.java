package com.exam.notification.controller;

import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamPublishedEvent;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import com.exam.common.security.UserPrincipal;
import com.exam.notification.entity.Notification;
import com.exam.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUserNotifications(principal.id())));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("count", notificationService.getUnreadCount(principal.id()))));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", notificationService.markRead(id, principal)));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        int updated = notificationService.markAllRead(principal.id());
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read", Map.of("updated", updated)));
    }

    @PostMapping("/remind/{examId}")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> sendReminder(@PathVariable Long examId) {
        int count = notificationService.sendExamReminder(examId);
        return ResponseEntity.ok(ApiResponse.ok("Reminder sent to " + count + " students", Map.of("sentCount", count)));
    }

    @PostMapping("/internal/exam-published")
    public ResponseEntity<ApiResponse<Void>> onExamPublished(@RequestBody ExamPublishedEvent event) {
        notificationService.handleExamPublished(event);
        return ResponseEntity.ok(ApiResponse.ok("Notifications queued", null));
    }

    @PostMapping("/internal/exam-submitted")
    public ResponseEntity<ApiResponse<Void>> onExamSubmitted(@RequestBody ExamSubmittedEvent event) {
        notificationService.handleExamSubmitted(event);
        return ResponseEntity.ok(ApiResponse.ok("Notification created", null));
    }

    @PostMapping("/internal/result-generated")
    public ResponseEntity<ApiResponse<Void>> onResultGenerated(@RequestBody ResultGeneratedEvent event) {
        notificationService.handleResultGenerated(event);
        return ResponseEntity.ok(ApiResponse.ok("Notification created", null));
    }
}
