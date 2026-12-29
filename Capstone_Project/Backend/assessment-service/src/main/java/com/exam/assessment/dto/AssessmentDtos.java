package com.exam.assessment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AssessmentDtos {

    public record OptionDto(String optionKey, String optionText) {}

    public record StudentQuestionView(
            Long id,
            Integer displayOrder,
            String questionText,
            String subject,
            String topic,
            String difficulty,
            String questionType,
            BigDecimal marks,
            String starterCode,
            String programmingLanguage,
            List<OptionDto> options
    ) {}

    public record SavedAnswerDto(
            Long questionId,
            String selectedOptionKey,
            String programmingAnswer,
            Boolean markedForReview,
            Boolean isCorrect,
            BigDecimal marksAwarded
    ) {}

    public record SaveAnswerRequest(
            Long questionId,
            String selectedOptionKey,
            String programmingAnswer,
            Boolean markedForReview,
            Integer currentQuestionIndex
    ) {}

    public record SubmitAttemptRequest(Boolean autoSubmitted) {}

    public record AttemptSummaryDto(
            Long attemptId,
            Long examId,
            String examTitle,
            String subject,
            Long studentId,
            String studentName,
            String studentEmail,
            String status,
            Boolean autoSubmitted,
            LocalDateTime startedAt,
            LocalDateTime expiresAt,
            LocalDateTime submittedAt,
            int answeredCount
    ) {}

    public record AttemptSessionDto(
            Long attemptId,
            Long examId,
            String examTitle,
            String subject,
            String instructions,
            Integer durationMinutes,
            BigDecimal totalMarks,
            BigDecimal passingPercentage,
            String status,
            Boolean autoSubmitted,
            LocalDateTime startedAt,
            LocalDateTime expiresAt,
            LocalDateTime submittedAt,
            LocalDateTime serverTime,
            long remainingSeconds,
            Integer currentQuestionIndex,
            List<StudentQuestionView> questions,
            List<SavedAnswerDto> answers
    ) {}

    public record SubmitResponseDto(
            Long attemptId,
            Long examId,
            Long resultId,
            String status,
            Boolean autoSubmitted,
            BigDecimal obtainedMarks,
            BigDecimal totalMarks,
            BigDecimal percentage,
            String resultStatus,
            LocalDateTime submittedAt
    ) {}

    // Internal Feign DTOs
    public record AssignQuestionItem(Long questionId, Integer displayOrder, BigDecimal marksOverride) {}

    public record InternalExamDto(
            Long id,
            String title,
            String description,
            String subject,
            Integer durationMinutes,
            BigDecimal totalMarks,
            BigDecimal passingPercentage,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status,
            String instructions,
            Long createdBy,
            List<AssignQuestionItem> questions
    ) {}

    public record BatchIdsRequest(List<Long> ids) {}

    public record FullQuestionDto(
            Long id,
            String questionText,
            String subject,
            String topic,
            String difficulty,
            String questionType,
            BigDecimal marks,
            String correctOptionKey,
            String starterCode,
            String expectedOutput,
            String programmingLanguage,
            String explanation,
            List<OptionDto> options
    ) {}

    public record CreateResultRequest(
            Long attemptId,
            Long examId,
            Long studentId,
            int totalQuestions,
            int attemptedQuestions,
            int correctAnswers,
            int wrongAnswers,
            BigDecimal totalMarks,
            BigDecimal obtainedMarks,
            BigDecimal percentage,
            BigDecimal passingPercentage,
            String status,
            LocalDateTime evaluatedAt
    ) {}

    public record ResultIdResponse(Long id, String status, BigDecimal obtainedMarks, BigDecimal totalMarks, BigDecimal percentage) {}

    public record UserBasicDto(Long id, String fullName, String email, String rollNumber, String department) {}
}
