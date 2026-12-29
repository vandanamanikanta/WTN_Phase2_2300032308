package com.exam.exam.service;

import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamPublishedEvent;
import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.UserPrincipal;
import com.exam.exam.client.AuthAuditClient;
import com.exam.exam.client.QuestionClient;
import com.exam.exam.dto.ExamDtos.*;
import com.exam.exam.entity.Exam;
import com.exam.exam.entity.ExamQuestion;
import com.exam.exam.repository.ExamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExamService {
    private static final Logger log = LoggerFactory.getLogger(ExamService.class);

    private final ExamRepository examRepository;
    private final QuestionClient questionClient;
    private final AuthAuditClient authAuditClient;
    private final ExamEventPublisher eventPublisher;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public ExamService(ExamRepository examRepository,
                       QuestionClient questionClient,
                       AuthAuditClient authAuditClient,
                       ExamEventPublisher eventPublisher) {
        this.examRepository = examRepository;
        this.questionClient = questionClient;
        this.authAuditClient = authAuditClient;
        this.eventPublisher = eventPublisher;
    }

    public List<ExamDto> list(String q, String subject, String status, UserPrincipal principal) {
        if (principal.isStudent()) {
            return examRepository.search(null, Exam.ExamStatus.PUBLISHED, blankToNull(subject), blankToNull(q))
                    .stream().map(e -> toDto(e, false, Map.of())).toList();
        }
        Long ownerId = principal.isFaculty() ? principal.id() : null;
        Exam.ExamStatus statusEnum = parseStatus(status);
        return examRepository.search(ownerId, statusEnum, blankToNull(subject), blankToNull(q))
                .stream().map(e -> toDto(e, false, Map.of())).toList();
    }

    public ExamDto getById(Long id, UserPrincipal principal) {
        Exam exam = findExam(id);
        if (principal.isStudent()) {
            if (exam.getStatus() != Exam.ExamStatus.PUBLISHED) {
                throw new ForbiddenException("This examination is not available");
            }
            return toDto(exam, false, Map.of());
        }
        if (principal.isFaculty() && !exam.getCreatedBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view your own examinations");
        }
        Map<Long, QuestionSummary> qMap = fetchQuestionSummaries(exam);
        return toDto(exam, true, qMap);
    }

    @Transactional
    public ExamDto create(ExamRequest req, UserPrincipal principal) {
        validateWindow(req.startTime(), req.endTime());
        Exam exam = new Exam();
        applyRequest(exam, req);
        exam.setStatus(Exam.ExamStatus.DRAFT);
        exam.setTotalMarks(BigDecimal.ZERO);
        exam.setCreatedBy(principal.id());
        exam = examRepository.save(exam);
        audit(principal, "EXAM_CREATED", exam.getId(), "Created draft exam: " + exam.getTitle());
        return toDto(exam, true, Map.of());
    }

    @Transactional
    public ExamDto update(Long id, ExamRequest req, UserPrincipal principal) {
        Exam exam = findOwnedExam(id, principal);
        validateWindow(req.startTime(), req.endTime());
        applyRequest(exam, req);
        exam = examRepository.save(exam);
        audit(principal, "EXAM_UPDATED", exam.getId(), "Updated exam: " + exam.getTitle());
        return toDto(exam, true, fetchQuestionSummaries(exam));
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        Exam exam = findOwnedExam(id, principal);
        if (exam.getStatus() != Exam.ExamStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT examinations can be deleted. Archive published exams instead.");
        }
        examRepository.delete(exam);
        audit(principal, "EXAM_DELETED", id, "Deleted draft exam: " + exam.getTitle());
    }

    @Transactional
    public ExamDto assignQuestions(Long id, AssignQuestionsRequest req, UserPrincipal principal) {
        Exam exam = findOwnedExam(id, principal);
        List<AssignQuestionItem> items = req.questions() == null ? List.of() : req.questions();

        Set<Long> seen = new HashSet<>();
        List<Long> ids = new ArrayList<>();
        for (AssignQuestionItem item : items) {
            if (item.questionId() == null) throw new BadRequestException("Question ID is required");
            if (!seen.add(item.questionId())) throw new BadRequestException("Duplicate question ID: " + item.questionId());
            ids.add(item.questionId());
        }

        Map<Long, QuestionSummary> qMap = Map.of();
        if (!ids.isEmpty()) {
            qMap = fetchSummariesByIds(ids);
            if (qMap.size() != ids.size()) {
                throw new BadRequestException("One or more selected questions do not exist or were deleted");
            }
        }

        exam.getExamQuestions().clear();
        BigDecimal total = BigDecimal.ZERO;
        int order = 1;
        for (AssignQuestionItem item : items) {
            QuestionSummary qs = qMap.get(item.questionId());
            int displayOrder = item.displayOrder() != null ? item.displayOrder() : order++;
            BigDecimal override = item.marksOverride();
            BigDecimal effectiveMarks = override != null ? override : qs.marks();
            if (effectiveMarks.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Question marks must be greater than zero");
            }
            exam.getExamQuestions().add(new ExamQuestion(exam, item.questionId(), displayOrder, override));
            total = total.add(effectiveMarks);
        }
        exam.setTotalMarks(total);
        exam = examRepository.save(exam);
        audit(principal, "EXAM_QUESTIONS_ASSIGNED", exam.getId(),
                "Assigned " + items.size() + " questions (total marks: " + total + ") to " + exam.getTitle());
        return toDto(exam, true, qMap);
    }

    @Transactional
    public ExamDto publish(Long id, UserPrincipal principal) {
        Exam exam = findOwnedExam(id, principal);
        if (exam.getExamQuestions().isEmpty()) {
            throw new BadRequestException("Assign at least one question before publishing the examination");
        }
        validateWindow(exam.getStartTime(), exam.getEndTime());
        exam.setStatus(Exam.ExamStatus.PUBLISHED);
        exam = examRepository.save(exam);

        ExamPublishedEvent event = new ExamPublishedEvent(
                exam.getId(), exam.getTitle(), exam.getSubject(), exam.getDurationMinutes(),
                exam.getStartTime(), exam.getEndTime(), exam.getCreatedBy()
        );
        eventPublisher.publishExamPublished(event);
        audit(principal, "EXAM_PUBLISHED", exam.getId(), "Published exam: " + exam.getTitle());
        return toDto(exam, true, fetchQuestionSummaries(exam));
    }

    @Transactional
    public ExamDto archive(Long id, UserPrincipal principal) {
        Exam exam = findOwnedExam(id, principal);
        exam.setStatus(Exam.ExamStatus.ARCHIVED);
        exam = examRepository.save(exam);
        audit(principal, "EXAM_ARCHIVED", exam.getId(), "Archived exam: " + exam.getTitle());
        return toDto(exam, true, fetchQuestionSummaries(exam));
    }

    public Map<String, Object> getStats(UserPrincipal principal) {
        long total, published, draft, archived;
        if (principal.isAdmin()) {
            total = examRepository.count();
            published = examRepository.countByStatus(Exam.ExamStatus.PUBLISHED);
            draft = examRepository.countByStatus(Exam.ExamStatus.DRAFT);
            archived = examRepository.countByStatus(Exam.ExamStatus.ARCHIVED);
        } else {
            total = examRepository.countByCreatedBy(principal.id());
            published = examRepository.countByCreatedByAndStatus(principal.id(), Exam.ExamStatus.PUBLISHED);
            draft = examRepository.countByCreatedByAndStatus(principal.id(), Exam.ExamStatus.DRAFT);
            archived = examRepository.countByCreatedByAndStatus(principal.id(), Exam.ExamStatus.ARCHIVED);
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalExams", total);
        map.put("publishedExams", published);
        map.put("draftExams", draft);
        map.put("archivedExams", archived);
        return map;
    }

    public InternalExamDto getInternalExam(Long id) {
        Exam exam = findExam(id);
        List<AssignQuestionItem> items = exam.getExamQuestions().stream()
                .map(eq -> new AssignQuestionItem(eq.getQuestionId(), eq.getDisplayOrder(), eq.getMarksOverride()))
                .toList();
        return new InternalExamDto(
                exam.getId(), exam.getTitle(), exam.getDescription(), exam.getSubject(),
                exam.getDurationMinutes(), exam.getTotalMarks(), exam.getPassingPercentage(),
                exam.getStartTime(), exam.getEndTime(), exam.getStatus().name(),
                exam.getInstructions(), exam.getCreatedBy(), items
        );
    }

    private void applyRequest(Exam exam, ExamRequest req) {
        exam.setTitle(req.title().trim());
        exam.setDescription(blankToNull(req.description()));
        exam.setSubject(req.subject().trim());
        exam.setDurationMinutes(req.durationMinutes());
        exam.setPassingPercentage(req.passingPercentage() != null ? req.passingPercentage() : BigDecimal.valueOf(40.00));
        exam.setStartTime(req.startTime());
        exam.setEndTime(req.endTime());
        exam.setInstructions(blankToNull(req.instructions()));
    }

    private void validateWindow(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time");
        }
    }

    private Exam findExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Examination not found with ID: " + id));
    }

    private Exam findOwnedExam(Long id, UserPrincipal principal) {
        Exam exam = findExam(id);
        if (principal.isFaculty() && !exam.getCreatedBy().equals(principal.id())) {
            throw new ForbiddenException("You can only manage your own examinations");
        }
        return exam;
    }

    private Map<Long, QuestionSummary> fetchQuestionSummaries(Exam exam) {
        List<Long> ids = exam.getExamQuestions().stream().map(ExamQuestion::getQuestionId).toList();
        if (ids.isEmpty()) return Map.of();
        try {
            return fetchSummariesByIds(ids);
        } catch (Exception ex) {
            log.warn("Could not enrich question details for exam {}: {}", exam.getId(), ex.getMessage());
            return Map.of();
        }
    }

    private Map<Long, QuestionSummary> fetchSummariesByIds(List<Long> ids) {
        ApiResponse<List<QuestionSummary>> resp = questionClient.getQuestionsBatch(internalKey, new BatchIdsRequest(ids));
        if (resp == null || resp.getData() == null) return Map.of();
        return resp.getData().stream().collect(Collectors.toMap(QuestionSummary::id, Function.identity()));
    }

    private ExamDto toDto(Exam e, boolean includeQuestions, Map<Long, QuestionSummary> qMap) {
        LocalDateTime now = LocalDateTime.now();
        String availability;
        if (e.getStatus() != Exam.ExamStatus.PUBLISHED) {
            availability = e.getStatus().name();
        } else if (now.isBefore(e.getStartTime())) {
            availability = "UPCOMING";
        } else if (now.isAfter(e.getEndTime())) {
            availability = "ENDED";
        } else {
            availability = "AVAILABLE";
        }

        List<AssignedQuestionDto> assigned = includeQuestions
                ? e.getExamQuestions().stream().map(eq -> {
                    QuestionSummary qs = qMap.get(eq.getQuestionId());
                    return new AssignedQuestionDto(
                            eq.getQuestionId(), eq.getDisplayOrder(), eq.getMarksOverride(),
                            qs != null ? qs.questionText() : "Question #" + eq.getQuestionId(),
                            qs != null ? qs.topic() : null,
                            qs != null ? qs.difficulty() : null,
                            qs != null ? qs.questionType() : null,
                            qs != null ? qs.marks() : null
                    );
                }).toList()
                : List.of();

        return new ExamDto(
                e.getId(), e.getTitle(), e.getDescription(), e.getSubject(),
                e.getDurationMinutes(), e.getTotalMarks(), e.getPassingPercentage(),
                e.getStartTime(), e.getEndTime(), e.getStatus().name(), availability,
                e.getInstructions(), e.getCreatedBy(), e.getExamQuestions().size(),
                assigned, e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private void audit(UserPrincipal actor, String action, Long entityId, String details) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", actor.id());
            payload.put("userEmail", actor.email());
            payload.put("userRole", actor.role());
            payload.put("action", action);
            payload.put("entityType", "EXAM");
            payload.put("entityId", entityId);
            payload.put("details", details);
            authAuditClient.recordAudit(internalKey, payload);
        } catch (Exception ex) {
            log.debug("Audit log skipped: {}", ex.getMessage());
        }
    }

    private Exam.ExamStatus parseStatus(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw)) return null;
        try { return Exam.ExamStatus.valueOf(raw.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BadRequestException("Invalid status: " + raw); }
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
