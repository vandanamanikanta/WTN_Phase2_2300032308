package com.exam.result.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ResultDtos {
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

    public record OptionDto(String optionKey, String optionText) {}

    public record QuestionReviewItem(
            Long questionId,
            Integer displayOrder,
            String questionText,
            String questionType,
            String topic,
            String difficulty,
            BigDecimal marks,
            String selectedOptionKey,
            String correctOptionKey,
            String programmingAnswer,
            Boolean isCorrect,
            BigDecimal marksAwarded,
            String explanation,
            List<OptionDto> options
    ) {}

    public record ResultDto(
            Long id,
            Long attemptId,
            Long examId,
            String examTitle,
            String subject,
            Long studentId,
            String studentName,
            String studentEmail,
            String rollNumber,
            int totalQuestions,
            int attemptedQuestions,
            int correctAnswers,
            int wrongAnswers,
            BigDecimal totalMarks,
            BigDecimal obtainedMarks,
            BigDecimal percentage,
            BigDecimal passingPercentage,
            String status,
            LocalDateTime evaluatedAt,
            List<QuestionReviewItem> review
    ) {}

    public record ExamAnalyticsDto(
            Long examId,
            String examTitle,
            String subject,
            int totalSubmissions,
            int passCount,
            int failCount,
            double passPercentage,
            BigDecimal highestMarks,
            BigDecimal lowestMarks,
            BigDecimal averageMarks,
            double averagePercentage,
            BigDecimal totalMarks,
            Map<String, Long> scoreDistribution,
            List<ResultDto> results
    ) {}

    // Internal Feign DTOs
    public record AssignQuestionItem(Long questionId, Integer displayOrder, BigDecimal marksOverride) {}
    public record InternalExamDto(Long id, String title, String subject, BigDecimal totalMarks,
                                  BigDecimal passingPercentage, Long createdBy, List<AssignQuestionItem> questions) {}
    public record BatchIdsRequest(List<Long> ids) {}
    public record FullQuestionDto(Long id, String questionText, String topic, String difficulty,
                                  String questionType, BigDecimal marks, String correctOptionKey,
                                  String explanation, List<OptionDto> options) {}
    public record SavedAnswerDto(Long questionId, String selectedOptionKey, String programmingAnswer,
                                 Boolean markedForReview, Boolean isCorrect, BigDecimal marksAwarded) {}
    public record UserBasicDto(Long id, String fullName, String email, String rollNumber, String department) {}
}
