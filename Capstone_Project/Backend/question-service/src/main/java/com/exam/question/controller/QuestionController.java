package com.exam.question.controller;

import com.exam.common.dto.ApiResponse;
import com.exam.common.security.UserPrincipal;
import com.exam.question.dto.QuestionDtos.*;
import com.exam.question.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<QuestionDto>>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "false") boolean mineOnly,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.search(q, subject, difficulty, type, principal, mineOnly)));
    }

    @GetMapping("/subjects")
    public ResponseEntity<ApiResponse<List<String>>> subjects() {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getSubjects()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getStats(principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionDto>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<QuestionDto>> create(
            @Valid @RequestBody QuestionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        QuestionDto created = questionService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Question created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Question updated successfully",
                questionService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        questionService.delete(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Question deleted successfully", null));
    }

    @PostMapping("/internal/batch")
    public ResponseEntity<ApiResponse<List<QuestionDto>>> batchInternal(@RequestBody BatchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getBatchInternal(request.ids())));
    }

    @PostMapping("/internal/batch-student")
    public ResponseEntity<ApiResponse<List<StudentQuestionDto>>> batchStudentInternal(@RequestBody BatchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getBatchStudentInternal(request.ids())));
    }
}
