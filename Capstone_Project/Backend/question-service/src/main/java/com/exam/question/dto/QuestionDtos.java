package com.exam.question.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class QuestionDtos {

    public record OptionDto(String optionKey, String optionText) {}

    public record QuestionRequest(
            @NotBlank(message = "Question text is required")
            String questionText,

            @NotBlank(message = "Subject is required")
            String subject,

            @NotBlank(message = "Topic is required")
            String topic,

            @NotBlank(message = "Difficulty is required")
            String difficulty,

            @NotBlank(message = "Question type is required")
            String questionType,

            @NotNull(message = "Marks are required")
            @DecimalMin(value = "0.5", message = "Marks must be at least 0.5")
            BigDecimal marks,

            String correctOptionKey,
            String starterCode,
            String expectedOutput,
            String programmingLanguage,
            String explanation,
            List<OptionDto> options
    ) {}

    public record QuestionDto(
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
            Long createdBy,
            List<OptionDto> options,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record StudentQuestionDto(
            Long id,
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

    public record BatchRequest(List<Long> ids) {}
}
