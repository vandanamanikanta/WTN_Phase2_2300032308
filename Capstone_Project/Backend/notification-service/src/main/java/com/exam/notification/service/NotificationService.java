package com.exam.notification.service;

import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamPublishedEvent;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.UserPrincipal;
import com.exam.notification.client.NotificationClients.AuthClient;
import com.exam.notification.client.NotificationClients.ExamClient;
import com.exam.notification.entity.Notification;
import com.exam.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final NotificationRepository notificationRepository;
    private final AuthClient authClient;
    private final ExamClient examClient;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public NotificationService(NotificationRepository notificationRepository,
                               AuthClient authClient,
                               ExamClient examClient) {
        this.notificationRepository = notificationRepository;
        this.authClient = authClient;
        this.examClient = examClient;
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public Notification markRead(Long id, UserPrincipal principal) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getUserId().equals(principal.id())) {
            throw new ForbiddenException("You can only modify your own notifications");
        }
        n.setIsRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public int markAllRead(Long userId) {
        return notificationRepository.markAllRead(userId);
    }

    @Transactional
    public void handleExamPublished(ExamPublishedEvent event) {
        List<Long> studentIds = fetchStudentIds();
        String when = event.getStartTime() != null ? event.getStartTime().format(FMT) : "soon";
        for (Long studentId : studentIds) {
            create(studentId,
                    "New Examination: " + event.getTitle(),
                    "A new " + event.getSubject() + " examination (" + event.getDurationMinutes() +
                            " mins) has been published. Window opens " + when + ".",
                    Notification.NotificationType.EXAM_PUBLISHED,
                    event.getExamId(), "EXAM");
        }
        log.info("Created EXAM_PUBLISHED notifications for {} students (exam {})", studentIds.size(), event.getExamId());
    }

    @Transactional
    public void handleExamSubmitted(ExamSubmittedEvent event) {
        String mode = event.isAutoSubmitted() ? "automatically submitted when time expired" : "submitted successfully";
        create(event.getStudentId(),
                "Submission Confirmed: " + event.getExamTitle(),
                "Your attempt for \"" + event.getExamTitle() + "\" was " + mode + ". Evaluation is complete.",
                Notification.NotificationType.EXAM_SUBMITTED,
                event.getAttemptId(), "ATTEMPT");
    }

    @Transactional
    public void handleResultGenerated(ResultGeneratedEvent event) {
        create(event.getStudentId(),
                "Result Published: " + event.getExamTitle(),
                "You scored " + event.getObtainedMarks() + "/" + event.getTotalMarks() +
                        " (" + event.getPercentage() + "%) — Status: " + event.getStatus() + ".",
                Notification.NotificationType.RESULT_GENERATED,
                event.getResultId(), "RESULT");
    }

    @Transactional
    public int sendExamReminder(Long examId) {
        ApiResponse<Map<String, Object>> examResp = examClient.getExamInternal(internalKey, examId);
        Map<String, Object> exam = examResp != null ? examResp.getData() : null;
        String title = exam != null ? String.valueOf(exam.get("title")) : "Exam #" + examId;
        String startTime = exam != null ? String.valueOf(exam.get("startTime")).replace("T", " ") : "";

        List<Long> studentIds = fetchStudentIds();
        for (Long studentId : studentIds) {
            create(studentId,
                    "Reminder: " + title,
                    "Friendly reminder: \"" + title + "\" is scheduled for " + startTime +
                            ". Please log in before the window closes.",
                    Notification.NotificationType.EXAM_REMINDER,
                    examId, "EXAM");
        }
        return studentIds.size();
    }

    private void create(Long userId, String title, String message,
                        Notification.NotificationType type, Long refId, String refType) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setReferenceId(refId);
        n.setReferenceType(refType);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    private List<Long> fetchStudentIds() {
        try {
            ApiResponse<List<Long>> resp = authClient.getActiveStudentIds(internalKey);
            return (resp != null && resp.getData() != null) ? resp.getData() : List.of();
        } catch (Exception ex) {
            log.warn("Could not fetch student IDs from auth-service: {}", ex.getMessage());
            return List.of();
        }
    }
}
