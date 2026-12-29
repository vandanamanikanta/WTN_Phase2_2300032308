package com.exam.assessment.service;

import com.exam.assessment.client.ServiceClients.*;
import com.exam.assessment.dto.AssessmentDtos.*;
import com.exam.assessment.entity.ExamAttempt;
import com.exam.assessment.entity.StudentAnswer;
import com.exam.assessment.repository.ExamAttemptRepository;
import com.exam.common.dto.ApiResponse;
import com.exam.common.event.ExamSubmittedEvent;
import com.exam.common.event.ResultGeneratedEvent;
import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ConflictException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssessmentService {
    private static final Logger log = LoggerFactory.getLogger(AssessmentService.class);
    private static final long SUBMIT_GRACE_SECONDS = 10;

    private final ExamAttemptRepository attemptRepository;
    private final ExamClient examClient;
    private final QuestionClient questionClient;
    private final ResultClient resultClient;
    private final AuthClient authClient;
    private final AssessmentEventPublisher eventPublisher;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public AssessmentService(ExamAttemptRepository attemptRepository,
                             ExamClient examClient,
                             QuestionClient questionClient,
                             ResultClient resultClient,
                             AuthClient authClient,
                             AssessmentEventPublisher eventPublisher) {
        this.attemptRepository = attemptRepository;
        this.examClient = examClient;
        this.questionClient = questionClient;
        this.resultClient = resultClient;
        this.authClient = authClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AttemptSessionDto startOrResume(Long examId, UserPrincipal student) {
        InternalExamDto exam = fetchExam(examId);
        if (!"PUBLISHED".equalsIgnoreCase(exam.status())) {
            throw new BadRequestException("This examination is not currently published");
        }
        LocalDateTime now = LocalDateTime.now();

        Optional<ExamAttempt> existingOpt = attemptRepository.findByExamIdAndStudentId(examId, student.id());
        if (existingOpt.isPresent()) {
            ExamAttempt existing = existingOpt.get();
            if (existing.getStatus() != ExamAttempt.AttemptStatus.IN_PROGRESS) {
                throw new ConflictException("You have already submitted this examination");
            }
            if (!now.isBefore(existing.getExpiresAt())) {
                finalizeAttempt(existing, exam, true, student);
                throw new ConflictException("Your examination time has expired and your attempt was automatically submitted");
            }
            return buildSession(existing, exam, false);
        }

        if (now.isBefore(exam.startTime())) {
            throw new BadRequestException("This examination has not started yet");
        }
        if (now.isAfter(exam.endTime())) {
            throw new BadRequestException("This examination window has ended");
        }

        LocalDateTime durationExpiry = now.plusMinutes(exam.durationMinutes());
        LocalDateTime expiresAt = durationExpiry.isBefore(exam.endTime()) ? durationExpiry : exam.endTime();

        ExamAttempt attempt = new ExamAttempt();
        attempt.setExamId(examId);
        attempt.setStudentId(student.id());
        attempt.setStartedAt(now);
        attempt.setExpiresAt(expiresAt);
        attempt.setStatus(ExamAttempt.AttemptStatus.IN_PROGRESS);
        attempt.setAutoSubmitted(false);
        attempt.setCurrentQuestionIndex(0);
        attempt = attemptRepository.save(attempt);

        audit(student, "EXAM_STARTED", attempt.getId(), "Started exam: " + exam.title());
        return buildSession(attempt, exam, false);
    }

    @Transactional
    public AttemptSessionDto getSession(Long attemptId, UserPrincipal principal) {
        ExamAttempt attempt = findAttempt(attemptId);
        if (principal.isStudent() && !attempt.getStudentId().equals(principal.id())) {
            throw new ForbiddenException("You can only access your own examination attempt");
        }
        InternalExamDto exam = fetchExam(attempt.getExamId());
        if (principal.isFaculty() && !exam.createdBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view attempts for your own examinations");
        }

        LocalDateTime now = LocalDateTime.now();
        if (attempt.getStatus() == ExamAttempt.AttemptStatus.IN_PROGRESS && !now.isBefore(attempt.getExpiresAt())) {
            finalizeAttempt(attempt, exam, true, principal);
        }
        boolean includeEval = attempt.getStatus() != ExamAttempt.AttemptStatus.IN_PROGRESS;
        return buildSession(attempt, exam, includeEval);
    }

    @Transactional
    public Map<String, Object> saveAnswer(Long attemptId, SaveAnswerRequest req, UserPrincipal student) {
        ExamAttempt attempt = findAttempt(attemptId);
        if (!attempt.getStudentId().equals(student.id())) {
            throw new ForbiddenException("You cannot modify another student's attempt");
        }
        if (attempt.getStatus() != ExamAttempt.AttemptStatus.IN_PROGRESS) {
            throw new ConflictException("Cannot modify answers after submission");
        }

        LocalDateTime now = LocalDateTime.now();
        InternalExamDto exam = fetchExam(attempt.getExamId());
        if (now.isAfter(attempt.getExpiresAt().plusSeconds(SUBMIT_GRACE_SECONDS))) {
            finalizeAttempt(attempt, exam, true, student);
            throw new ConflictException("Time expired. Your examination has been automatically submitted.");
        }

        boolean validQuestion = exam.questions().stream()
                .anyMatch(q -> q.questionId().equals(req.questionId()));
        if (!validQuestion) {
            throw new BadRequestException("Question does not belong to this examination");
        }

        StudentAnswer ans = attempt.getAnswers().stream()
                .filter(a -> a.getQuestionId().equals(req.questionId()))
                .findFirst()
                .orElseGet(() -> {
                    StudentAnswer created = new StudentAnswer();
                    created.setAttempt(attempt);
                    created.setQuestionId(req.questionId());
                    attempt.getAnswers().add(created);
                    return created;
                });

        if (req.selectedOptionKey() != null) {
            ans.setSelectedOptionKey(req.selectedOptionKey().trim().isEmpty() ? null : req.selectedOptionKey().trim().toUpperCase());
        }
        if (req.programmingAnswer() != null) {
            ans.setProgrammingAnswer(req.programmingAnswer());
        }
        if (req.markedForReview() != null) {
            ans.setMarkedForReview(req.markedForReview());
        }
        if (req.currentQuestionIndex() != null && req.currentQuestionIndex() >= 0) {
            attempt.setCurrentQuestionIndex(req.currentQuestionIndex());
        }
        attemptRepository.save(attempt);

        long remaining = Math.max(0, Duration.between(now, attempt.getExpiresAt()).getSeconds());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("attemptId", attempt.getId());
        result.put("questionId", req.questionId());
        result.put("saved", true);
        result.put("remainingSeconds", remaining);
        result.put("serverTime", now);
        return result;
    }

    @Transactional
    public SubmitResponseDto submit(Long attemptId, SubmitAttemptRequest req, UserPrincipal student) {
        ExamAttempt attempt = findAttempt(attemptId);
        if (!attempt.getStudentId().equals(student.id())) {
            throw new ForbiddenException("You cannot submit another student's attempt");
        }
        if (attempt.getStatus() != ExamAttempt.AttemptStatus.IN_PROGRESS) {
            throw new ConflictException("This examination has already been submitted");
        }

        InternalExamDto exam = fetchExam(attempt.getExamId());
        boolean expired = LocalDateTime.now().isAfter(attempt.getExpiresAt());
        boolean auto = expired || (req != null && Boolean.TRUE.equals(req.autoSubmitted()));
        return finalizeAttempt(attempt, exam, auto, student);
    }

    private SubmitResponseDto finalizeAttempt(ExamAttempt attempt, InternalExamDto exam,
                                              boolean autoSubmitted, UserPrincipal actor) {
        LocalDateTime now = LocalDateTime.now();
        attempt.setSubmittedAt(now);
        attempt.setAutoSubmitted(autoSubmitted);
        attempt.setStatus(autoSubmitted ? ExamAttempt.AttemptStatus.AUTO_SUBMITTED : ExamAttempt.AttemptStatus.SUBMITTED);

        List<Long> qIds = exam.questions().stream().map(AssignQuestionItem::questionId).toList();
        Map<Long, BigDecimal> marksOverrideMap = exam.questions().stream()
                .filter(i -> i.marksOverride() != null)
                .collect(Collectors.toMap(AssignQuestionItem::questionId, AssignQuestionItem::marksOverride));

        ApiResponse<List<FullQuestionDto>> qResp = questionClient.getFullQuestions(internalKey, new BatchIdsRequest(qIds));
        Map<Long, FullQuestionDto> qMap = (qResp != null && qResp.getData() != null)
                ? qResp.getData().stream().collect(Collectors.toMap(FullQuestionDto::id, Function.identity()))
                : Map.of();

        Map<Long, StudentAnswer> ansMap = attempt.getAnswers().stream()
                .collect(Collectors.toMap(StudentAnswer::getQuestionId, Function.identity()));

        int totalQuestions = qIds.size();
        int attemptedQuestions = 0;
        int correctAnswers = 0;
        int wrongAnswers = 0;
        BigDecimal totalMarks = BigDecimal.ZERO;
        BigDecimal obtainedMarks = BigDecimal.ZERO;

        for (Long qId : qIds) {
            FullQuestionDto q = qMap.get(qId);
            if (q == null) continue;
            BigDecimal qMarks = marksOverrideMap.getOrDefault(qId, q.marks());
            totalMarks = totalMarks.add(qMarks);

            StudentAnswer ans = ansMap.get(qId);
            if (ans == null) continue;

            if ("MCQ".equalsIgnoreCase(q.questionType())) {
                String sel = ans.getSelectedOptionKey();
                if (sel != null && !sel.isBlank()) {
                    attemptedQuestions++;
                    if (sel.trim().equalsIgnoreCase(q.correctOptionKey())) {
                        ans.setIsCorrect(true);
                        ans.setMarksAwarded(qMarks);
                        correctAnswers++;
                        obtainedMarks = obtainedMarks.add(qMarks);
                    } else {
                        ans.setIsCorrect(false);
                        ans.setMarksAwarded(BigDecimal.ZERO);
                        wrongAnswers++;
                    }
                } else {
                    ans.setIsCorrect(false);
                    ans.setMarksAwarded(BigDecimal.ZERO);
                }
            } else {
                // Programming question records are stored for faculty review
                if (ans.getProgrammingAnswer() != null && !ans.getProgrammingAnswer().isBlank()) {
                    attemptedQuestions++;
                }
                ans.setIsCorrect(null);
                ans.setMarksAwarded(BigDecimal.ZERO);
            }
        }

        attemptRepository.save(attempt);

        BigDecimal percentage = totalMarks.compareTo(BigDecimal.ZERO) > 0
                ? obtainedMarks.multiply(BigDecimal.valueOf(100)).divide(totalMarks, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal passingPct = exam.passingPercentage() != null ? exam.passingPercentage() : BigDecimal.valueOf(40.00);
        String resultStatus = percentage.compareTo(passingPct) >= 0 ? "PASS" : "FAIL";

        CreateResultRequest resReq = new CreateResultRequest(
                attempt.getId(), exam.id(), attempt.getStudentId(),
                totalQuestions, attemptedQuestions, correctAnswers, wrongAnswers,
                totalMarks, obtainedMarks, percentage, passingPct, resultStatus, now
        );
        ApiResponse<ResultIdResponse> savedRes = resultClient.saveResult(internalKey, resReq);
        Long resultId = savedRes != null && savedRes.getData() != null ? savedRes.getData().id() : null;

        eventPublisher.publishSubmitted(new ExamSubmittedEvent(
                attempt.getId(), exam.id(), exam.title(), attempt.getStudentId(), autoSubmitted, now));
        eventPublisher.publishResultGenerated(new ResultGeneratedEvent(
                resultId, attempt.getId(), exam.id(), exam.title(), attempt.getStudentId(),
                obtainedMarks, totalMarks, percentage, resultStatus, now));

        audit(actor, autoSubmitted ? "EXAM_AUTO_SUBMITTED" : "EXAM_SUBMITTED", attempt.getId(),
                "Submitted exam '" + exam.title() + "' — Score: " + obtainedMarks + "/" + totalMarks + " (" + resultStatus + ")");

        return new SubmitResponseDto(
                attempt.getId(), exam.id(), resultId, attempt.getStatus().name(),
                autoSubmitted, obtainedMarks, totalMarks, percentage, resultStatus, now
        );
    }

    public List<AttemptSummaryDto> getMyAttempts(UserPrincipal student) {
        return attemptRepository.findByStudentIdOrderByStartedAtDesc(student.id()).stream()
                .map(a -> toSummary(a, null, student.fullName(), student.email()))
                .toList();
    }

    public List<AttemptSummaryDto> getAttemptsByExam(Long examId, UserPrincipal principal) {
        InternalExamDto exam = fetchExam(examId);
        if (principal.isFaculty() && !exam.createdBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view submissions for your own examinations");
        }
        return attemptRepository.findByExamIdOrderByStartedAtDesc(examId).stream()
                .map(a -> {
                    UserBasicDto u = fetchUserBasic(a.getStudentId());
                    return toSummary(a, exam, u != null ? u.fullName() : "Student #" + a.getStudentId(),
                            u != null ? u.email() : null);
                }).toList();
    }

    public List<SavedAnswerDto> getInternalReview(Long attemptId) {
        ExamAttempt attempt = findAttempt(attemptId);
        if (attempt.getStatus() == ExamAttempt.AttemptStatus.IN_PROGRESS) {
            throw new ForbiddenException("Review is not available before submission");
        }
        return attempt.getAnswers().stream()
                .map(a -> new SavedAnswerDto(a.getQuestionId(), a.getSelectedOptionKey(),
                        a.getProgrammingAnswer(), a.getMarkedForReview(), a.getIsCorrect(), a.getMarksAwarded()))
                .toList();
    }

    private AttemptSessionDto buildSession(ExamAttempt attempt, InternalExamDto exam, boolean includeEval) {
        List<Long> qIds = exam.questions().stream().map(AssignQuestionItem::questionId).toList();
        Map<Long, AssignQuestionItem> assignMap = exam.questions().stream()
                .collect(Collectors.toMap(AssignQuestionItem::questionId, Function.identity()));

        // Never return correctAnswer during attempt
        ApiResponse<List<FullQuestionDto>> qResp = questionClient.getStudentQuestions(internalKey, new BatchIdsRequest(qIds));
        Map<Long, FullQuestionDto> qMap = (qResp != null && qResp.getData() != null)
                ? qResp.getData().stream().collect(Collectors.toMap(FullQuestionDto::id, Function.identity()))
                : Map.of();

        List<StudentQuestionView> views = exam.questions().stream()
                .sorted(Comparator.comparingInt(i -> i.displayOrder() != null ? i.displayOrder() : 0))
                .map(i -> {
                    FullQuestionDto q = qMap.get(i.questionId());
                    if (q == null) return null;
                    BigDecimal marks = i.marksOverride() != null ? i.marksOverride() : q.marks();
                    return new StudentQuestionView(
                            q.id(), i.displayOrder(), q.questionText(), q.subject(), q.topic(),
                            q.difficulty(), q.questionType(), marks, q.starterCode(),
                            q.programmingLanguage(), q.options()
                    );
                })
                .filter(Objects::nonNull)
                .toList();

        List<SavedAnswerDto> answers = attempt.getAnswers().stream()
                .map(a -> new SavedAnswerDto(
                        a.getQuestionId(), a.getSelectedOptionKey(), a.getProgrammingAnswer(),
                        a.getMarkedForReview(), includeEval ? a.getIsCorrect() : null,
                        includeEval ? a.getMarksAwarded() : null))
                .toList();

        LocalDateTime now = LocalDateTime.now();
        long remaining = attempt.getStatus() == ExamAttempt.AttemptStatus.IN_PROGRESS
                ? Math.max(0, Duration.between(now, attempt.getExpiresAt()).getSeconds())
                : 0;

        return new AttemptSessionDto(
                attempt.getId(), exam.id(), exam.title(), exam.subject(), exam.instructions(),
                exam.durationMinutes(), exam.totalMarks(), exam.passingPercentage(),
                attempt.getStatus().name(), attempt.getAutoSubmitted(), attempt.getStartedAt(),
                attempt.getExpiresAt(), attempt.getSubmittedAt(), now, remaining,
                attempt.getCurrentQuestionIndex(), views, answers
        );
    }

    private AttemptSummaryDto toSummary(ExamAttempt a, InternalExamDto preloadedExam, String name, String email) {
        InternalExamDto exam = preloadedExam;
        if (exam == null) {
            try { exam = fetchExam(a.getExamId()); } catch (Exception ignored) {}
        }
        int answered = (int) a.getAnswers().stream()
                .filter(ans -> (ans.getSelectedOptionKey() != null && !ans.getSelectedOptionKey().isBlank())
                        || (ans.getProgrammingAnswer() != null && !ans.getProgrammingAnswer().isBlank()))
                .count();
        return new AttemptSummaryDto(
                a.getId(), a.getExamId(), exam != null ? exam.title() : "Exam #" + a.getExamId(),
                exam != null ? exam.subject() : null, a.getStudentId(), name, email,
                a.getStatus().name(), a.getAutoSubmitted(), a.getStartedAt(), a.getExpiresAt(),
                a.getSubmittedAt(), answered
        );
    }

    private ExamAttempt findAttempt(Long id) {
        return attemptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found with ID: " + id));
    }

    private InternalExamDto fetchExam(Long examId) {
        ApiResponse<InternalExamDto> resp = examClient.getExamInternal(internalKey, examId);
        if (resp == null || resp.getData() == null) {
            throw new ResourceNotFoundException("Examination not found with ID: " + examId);
        }
        return resp.getData();
    }

    private UserBasicDto fetchUserBasic(Long userId) {
        try {
            ApiResponse<UserBasicDto> resp = authClient.getUserBasic(internalKey, userId);
            return resp != null ? resp.getData() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void audit(UserPrincipal actor, String action, Long entityId, String details) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", actor.id());
            payload.put("userEmail", actor.email());
            payload.put("userRole", actor.role());
            payload.put("action", action);
            payload.put("entityType", "ATTEMPT");
            payload.put("entityId", entityId);
            payload.put("details", details);
            authClient.recordAudit(internalKey, payload);
        } catch (Exception ex) {
            log.debug("Audit log skipped: {}", ex.getMessage());
        }
    }
}
