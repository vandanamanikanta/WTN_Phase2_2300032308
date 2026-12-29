package com.exam.exam.service;

import com.exam.common.event.ExamPublishedEvent;
import com.exam.exam.client.NotificationClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ExamEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(ExamEventPublisher.class);
    public static final String TOPIC_EXAM_PUBLISHED = "exam.published";

    private final NotificationClient notificationClient;

    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public ExamEventPublisher(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void publishExamPublished(ExamPublishedEvent event) {
        if (kafkaEnabled && kafkaTemplate != null) {
            try {
                kafkaTemplate.send(TOPIC_EXAM_PUBLISHED, String.valueOf(event.getExamId()), event);
                log.info("Published ExamPublishedEvent to Kafka for exam {}", event.getExamId());
                return;
            } catch (Exception ex) {
                log.warn("Kafka send failed for exam {}, falling back to REST notification: {}",
                        event.getExamId(), ex.getMessage());
            }
        }
        try {
            notificationClient.notifyExamPublished(internalKey, event);
        } catch (Exception ex) {
            log.warn("Notification service unavailable for exam {}: {}", event.getExamId(), ex.getMessage());
        }
    }
}
