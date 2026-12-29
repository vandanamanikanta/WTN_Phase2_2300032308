package com.exam.assessment.service;

import com.exam.assessment.client.ServiceClients.NotificationClient;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AssessmentEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(AssessmentEventPublisher.class);
    public static final String TOPIC_EXAM_SUBMITTED = "exam.submitted";
    public static final String TOPIC_RESULT_GENERATED = "result.generated";

    private final NotificationClient notificationClient;

    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public AssessmentEventPublisher(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void publishSubmitted(ExamSubmittedEvent event) {
        if (kafkaEnabled && kafkaTemplate != null) {
            try {
                kafkaTemplate.send(TOPIC_EXAM_SUBMITTED, String.valueOf(event.getAttemptId()), event);
                log.info("Published ExamSubmittedEvent to Kafka for attempt {}", event.getAttemptId());
                return;
            } catch (Exception ex) {
                log.warn("Kafka send failed, falling back to REST notification: {}", ex.getMessage());
            }
        }
        try {
            notificationClient.notifySubmitted(internalKey, event);
        } catch (Exception ex) {
            log.warn("Notification fallback failed for attempt {}: {}", event.getAttemptId(), ex.getMessage());
        }
    }

    public void publishResultGenerated(ResultGeneratedEvent event) {
        if (kafkaEnabled && kafkaTemplate != null) {
            try {
                kafkaTemplate.send(TOPIC_RESULT_GENERATED, String.valueOf(event.getResultId()), event);
                log.info("Published ResultGeneratedEvent to Kafka for result {}", event.getResultId());
                return;
            } catch (Exception ex) {
                log.warn("Kafka send failed, falling back to REST notification: {}", ex.getMessage());
            }
        }
        try {
            notificationClient.notifyResult(internalKey, event);
        } catch (Exception ex) {
            log.warn("Notification fallback failed for result {}: {}", event.getResultId(), ex.getMessage());
        }
    }
}
