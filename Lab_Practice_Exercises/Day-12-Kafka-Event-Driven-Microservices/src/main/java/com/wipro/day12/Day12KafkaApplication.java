package com.wipro.day12;

import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
public class Day12KafkaApplication {
    public static final String TOPIC_STUDENT_EVENTS = "student-events";

    public static void main(String[] args) {
        SpringApplication.run(Day12KafkaApplication.class, args);
    }

    @Bean
    @ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
    public NewTopic studentEventsTopic() {
        return TopicBuilder.name(TOPIC_STUDENT_EVENTS).partitions(1).replicas(1).build();
    }
}

record StudentRegisteredEvent(Long studentId, String studentName, String department, String email, LocalDateTime registeredAt) {}

@Service
class MarksConsumerStore {
    private static final Logger log = LoggerFactory.getLogger(MarksConsumerStore.class);
    private final List<StudentRegisteredEvent> receivedEvents = new CopyOnWriteArrayList<>();

    public void processEvent(StudentRegisteredEvent event) {
        receivedEvents.add(event);
        log.info("Marks Service initialized profile for student {} ({}) in {}",
                event.studentId(), event.studentName(), event.department());
    }

    public List<StudentRegisteredEvent> getReceivedEvents() {
        return receivedEvents;
    }
}

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
class StudentEventKafkaConsumer {
    private final MarksConsumerStore store;
    StudentEventKafkaConsumer(MarksConsumerStore store) { this.store = store; }

    @KafkaListener(topics = Day12KafkaApplication.TOPIC_STUDENT_EVENTS, groupId = "marks-service-group")
    public void consume(StudentRegisteredEvent event) {
        store.processEvent(event);
    }
}

@Service
class StudentEventProducer {
    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;
    private final MarksConsumerStore localFallback;
    @Value("${app.kafka.enabled:false}") private boolean kafkaEnabled;

    StudentEventProducer(MarksConsumerStore localFallback) {
        this.localFallback = localFallback;
    }

    public String publish(StudentRegisteredEvent event) {
        if (kafkaEnabled && kafkaTemplate != null) {
            kafkaTemplate.send(Day12KafkaApplication.TOPIC_STUDENT_EVENTS, String.valueOf(event.studentId()), event);
            return "Published to Kafka topic 'student-events'";
        }
        // Local fallback when Kafka broker is not started
        localFallback.processEvent(event);
        return "KAFKA_ENABLED=false — processed via local in-process fallback";
    }
}

@RestController
@RequestMapping("/api/events")
class StudentEventController {
    private final StudentEventProducer producer;
    private final MarksConsumerStore consumerStore;

    StudentEventController(StudentEventProducer producer, MarksConsumerStore consumerStore) {
        this.producer = producer;
        this.consumerStore = consumerStore;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> body) {
        StudentRegisteredEvent event = new StudentRegisteredEvent(
                ((Number) body.getOrDefault("studentId", 1)).longValue(),
                Objects.toString(body.get("studentName"), "Aarav Patel"),
                Objects.toString(body.get("department"), "CSE"),
                Objects.toString(body.get("email"), "aarav@college.edu"),
                LocalDateTime.now()
        );
        String delivery = producer.publish(event);
        return Map.of("status", delivery, "topic", Day12KafkaApplication.TOPIC_STUDENT_EVENTS, "event", event);
    }

    @GetMapping("/marks-received")
    public List<StudentRegisteredEvent> received() {
        return consumerStore.getReceivedEvents();
    }
}
