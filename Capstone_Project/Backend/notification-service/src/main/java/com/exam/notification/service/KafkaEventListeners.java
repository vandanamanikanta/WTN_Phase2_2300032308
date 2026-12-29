package com.exam.notification.service;

import com.exam.common.event.ExamPublishedEvent;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaEventListeners {
    private static final Logger log = LoggerFactory.getLogger(KafkaEventListeners.class);
    private final NotificationService notificationService;

    public KafkaEventListeners(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "exam.published", groupId = "notification-service-group")
    public void onExamPublished(ExamPublishedEvent event) {
        log.info("Kafka consumed ExamPublishedEvent for exam {}", event.getExamId());
        notificationService.handleExamPublished(event);
    }

    @KafkaListener(topics = "exam.submitted", groupId = "notification-service-group")
    public void onExamSubmitted(ExamSubmittedEvent event) {
        log.info("Kafka consumed ExamSubmittedEvent for attempt {}", event.getAttemptId());
        notificationService.handleExamSubmitted(event);
    }

    @KafkaListener(topics = "result.generated", groupId = "notification-service-group")
    public void onResultGenerated(ResultGeneratedEvent event) {
        log.info("Kafka consumed ResultGeneratedEvent for result {}", event.getResultId());
        notificationService.handleResultGenerated(event);
    }
}
