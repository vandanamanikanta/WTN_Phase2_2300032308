package com.exam.exam.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ExamDtos {

    public record ExamRequest(
            @NotBlank(message = "Exam title is required")
            String title,
            String description,
            @NotBlank(message = "Subject is required")
            String subject,
            @NotNull(message = "Duration is required")
            @Min(value = 1, message = "Duration must be at least 1 minute")
            Integer durationMinutes,
            @DecimalMin(value = "1.0", message = "Passing percentage must be between 1 and 100")
            @DecimalMax(value = "100.0", message = "Passing percentage must be between 1 and 100")
            BigDecimal passingPercentage,
            @NotNull(message = "Start time is required")
            LocalDateTime startTime,
            @NotNull(message = "End time is required")
            LocalDateTime endTime,
            String instructions
    ) {}

    public record AssignQuestionItem(Long questionId, Integer displayOrder, BigDecimal marksOverride) {}

    public record AssignQuestionsRequest(List<AssignQuestionItem> questions) {}

    public record AssignedQuestionDto(
            Long questionId,
            Integer displayOrder,
            BigDecimal marksOverride,
            String questionText,
            String topic,
            String difficulty,
            String questionType,
            BigDecimal defaultMarks
    ) {}

    public record ExamDto(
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
            String availability,
            String instructions,
            Long createdBy,
            int questionCount,
            List<AssignedQuestionDto> assignedQuestions,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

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

    public record QuestionSummary(
            Long id,
            String questionText,
            String subject,
            String topic,
            String difficulty,
            String questionType,
            BigDecimal marks
    ) {}

    public record BatchIdsRequest(List<Long> ids) {}
}
