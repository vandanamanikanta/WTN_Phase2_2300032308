package com.exam.result.service;

import com.exam.common.dto.ApiResponse;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.UserPrincipal;
import com.exam.result.client.ResultClients.*;
import com.exam.result.dto.ResultDtos.*;
import com.exam.result.entity.Result;
import com.exam.result.repository.ResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ResultService {
    private static final Logger log = LoggerFactory.getLogger(ResultService.class);

    private final ResultRepository resultRepository;
    private final ExamClient examClient;
    private final QuestionClient questionClient;
    private final AssessmentClient assessmentClient;
    private final AuthClient authClient;

    @Value("${app.internal-service-key}")
    private String internalKey;

    public ResultService(ResultRepository resultRepository,
                         ExamClient examClient,
                         QuestionClient questionClient,
                         AssessmentClient assessmentClient,
                         AuthClient authClient) {
        this.resultRepository = resultRepository;
        this.examClient = examClient;
        this.questionClient = questionClient;
        this.assessmentClient = assessmentClient;
        this.authClient = authClient;
    }

    @Transactional
    public ResultDto saveInternal(CreateResultRequest req) {
        // Idempotency: prevent repeated result generation for the same attempt
        Optional<Result> existing = resultRepository.findByAttemptId(req.attemptId());
        if (existing.isPresent()) {
            return toDto(existing.get(), null, null, List.of());
        }

        Result r = new Result();
        r.setAttemptId(req.attemptId());
        r.setExamId(req.examId());
        r.setStudentId(req.studentId());
        r.setTotalQuestions(req.totalQuestions());
        r.setAttemptedQuestions(req.attemptedQuestions());
        r.setCorrectAnswers(req.correctAnswers());
        r.setWrongAnswers(req.wrongAnswers());
        r.setTotalMarks(req.totalMarks());
        r.setObtainedMarks(req.obtainedMarks());
        r.setPercentage(req.percentage());
        r.setPassingPercentage(req.passingPercentage());
        r.setStatus("PASS".equalsIgnoreCase(req.status()) ? Result.ResultStatus.PASS : Result.ResultStatus.FAIL);
        r.setEvaluatedAt(req.evaluatedAt() != null ? req.evaluatedAt() : LocalDateTime.now());
        r = resultRepository.save(r);
        return toDto(r, null, null, List.of());
    }

    public List<ResultDto> getMyResults(UserPrincipal student) {
        return resultRepository.findByStudentIdOrderByEvaluatedAtDesc(student.id()).stream()
                .map(r -> {
                    InternalExamDto exam = fetchExam(r.getExamId());
                    UserBasicDto user = new UserBasicDto(student.id(), student.fullName(), student.email(), null, null);
                    return toDto(r, exam, user, List.of());
                })
                .toList();
    }

    public ResultDto getById(Long id, UserPrincipal principal) {
        Result r = resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found with ID: " + id));
        InternalExamDto exam = fetchExam(r.getExamId());

        if (principal.isStudent() && !r.getStudentId().equals(principal.id())) {
            throw new ForbiddenException("You can only view your own examination results");
        }
        if (principal.isFaculty() && exam != null && !exam.createdBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view results for your own examinations");
        }

        UserBasicDto user = fetchUser(r.getStudentId());
        List<QuestionReviewItem> review = buildReview(r, exam);
        return toDto(r, exam, user, review);
    }

    public List<ResultDto> getByExam(Long examId, UserPrincipal principal) {
        InternalExamDto exam = fetchExam(examId);
        if (principal.isFaculty() && exam != null && !exam.createdBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view results for your own examinations");
        }
        return resultRepository.findByExamIdOrderByPercentageDesc(examId).stream()
                .map(r -> toDto(r, exam, fetchUser(r.getStudentId()), List.of()))
                .toList();
    }

    public ExamAnalyticsDto getExamAnalytics(Long examId, UserPrincipal principal) {
        InternalExamDto exam = fetchExam(examId);
        if (principal.isFaculty() && exam != null && !exam.createdBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view analytics for your own examinations");
        }
        List<Result> list = resultRepository.findByExamIdOrderByPercentageDesc(examId);
        int total = list.size();
        int passCount = (int) list.stream().filter(r -> r.getStatus() == Result.ResultStatus.PASS).count();
        int failCount = total - passCount;
        double passPct = total > 0 ? round2((passCount * 100.0) / total) : 0.0;

        BigDecimal highest = list.stream().map(Result::getObtainedMarks).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal lowest = list.stream().map(Result::getObtainedMarks).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal avgMarks = total > 0
                ? list.stream().map(Result::getObtainedMarks).reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        double avgPct = total > 0
                ? round2(list.stream().mapToDouble(r -> r.getPercentage().doubleValue()).average().orElse(0.0))
                : 0.0;

        Map<String, Long> dist = new LinkedHashMap<>();
        dist.put("0-39%", list.stream().filter(r -> r.getPercentage().doubleValue() < 40).count());
        dist.put("40-59%", list.stream().filter(r -> r.getPercentage().doubleValue() >= 40 && r.getPercentage().doubleValue() < 60).count());
        dist.put("60-79%", list.stream().filter(r -> r.getPercentage().doubleValue() >= 60 && r.getPercentage().doubleValue() < 80).count());
        dist.put("80-100%", list.stream().filter(r -> r.getPercentage().doubleValue() >= 80).count());

        List<ResultDto> dtos = list.stream()
                .map(r -> toDto(r, exam, fetchUser(r.getStudentId()), List.of()))
                .toList();

        return new ExamAnalyticsDto(
                examId,
                exam != null ? exam.title() : "Exam #" + examId,
                exam != null ? exam.subject() : null,
                total, passCount, failCount, passPct, highest, lowest, avgMarks, avgPct,
                exam != null ? exam.totalMarks() : BigDecimal.ZERO,
                dist, dtos
        );
    }

    public Map<String, Object> getPlatformStats() {
        List<Result> all = resultRepository.findAll();
        long total = all.size();
        long passed = resultRepository.countByStatus(Result.ResultStatus.PASS);
        double avgPct = total > 0
                ? round2(all.stream().mapToDouble(r -> r.getPercentage().doubleValue()).average().orElse(0.0))
                : 0.0;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalResults", total);
        map.put("passedResults", passed);
        map.put("failedResults", total - passed);
        map.put("passPercentage", total > 0 ? round2((passed * 100.0) / total) : 0.0);
        map.put("averagePercentage", avgPct);
        return map;
    }

    private List<QuestionReviewItem> buildReview(Result r, InternalExamDto exam) {
        if (exam == null || exam.questions() == null || exam.questions().isEmpty()) return List.of();
        try {
            List<Long> qIds = exam.questions().stream().map(AssignQuestionItem::questionId).toList();
            ApiResponse<List<FullQuestionDto>> qResp = questionClient.getFullQuestions(internalKey, new BatchIdsRequest(qIds));
            ApiResponse<List<SavedAnswerDto>> aResp = assessmentClient.getAttemptReview(internalKey, r.getAttemptId());

            Map<Long, FullQuestionDto> qMap = (qResp != null && qResp.getData() != null)
                    ? qResp.getData().stream().collect(Collectors.toMap(FullQuestionDto::id, Function.identity()))
                    : Map.of();
            Map<Long, SavedAnswerDto> aMap = (aResp != null && aResp.getData() != null)
                    ? aResp.getData().stream().collect(Collectors.toMap(SavedAnswerDto::questionId, Function.identity()))
                    : Map.of();

            return exam.questions().stream()
                    .sorted(Comparator.comparingInt(i -> i.displayOrder() != null ? i.displayOrder() : 0))
                    .map(item -> {
                        FullQuestionDto q = qMap.get(item.questionId());
                        if (q == null) return null;
                        SavedAnswerDto a = aMap.get(item.questionId());
                        BigDecimal marks = item.marksOverride() != null ? item.marksOverride() : q.marks();
                        return new QuestionReviewItem(
                                q.id(), item.displayOrder(), q.questionText(), q.questionType(),
                                q.topic(), q.difficulty(), marks,
                                a != null ? a.selectedOptionKey() : null,
                                q.correctOptionKey(),
                                a != null ? a.programmingAnswer() : null,
                                a != null ? a.isCorrect() : false,
                                a != null && a.marksAwarded() != null ? a.marksAwarded() : BigDecimal.ZERO,
                                q.explanation(),
                                q.options()
                        );
                    })
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception ex) {
            log.warn("Could not build detailed review for result {}: {}", r.getId(), ex.getMessage());
            return List.of();
        }
    }

    private ResultDto toDto(Result r, InternalExamDto exam, UserBasicDto user, List<QuestionReviewItem> review) {
        return new ResultDto(
                r.getId(), r.getAttemptId(), r.getExamId(),
                exam != null ? exam.title() : "Exam #" + r.getExamId(),
                exam != null ? exam.subject() : null,
                r.getStudentId(),
                user != null ? user.fullName() : "Student #" + r.getStudentId(),
                user != null ? user.email() : null,
                user != null ? user.rollNumber() : null,
                r.getTotalQuestions(), r.getAttemptedQuestions(), r.getCorrectAnswers(), r.getWrongAnswers(),
                r.getTotalMarks(), r.getObtainedMarks(), r.getPercentage(), r.getPassingPercentage(),
                r.getStatus().name(), r.getEvaluatedAt(), review
        );
    }

    private InternalExamDto fetchExam(Long examId) {
        try {
            ApiResponse<InternalExamDto> resp = examClient.getExamInternal(internalKey, examId);
            return resp != null ? resp.getData() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private UserBasicDto fetchUser(Long userId) {
        try {
            ApiResponse<UserBasicDto> resp = authClient.getUserBasic(internalKey, userId);
            return resp != null ? resp.getData() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
