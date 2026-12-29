package com.exam.exam.controller;

import com.exam.common.dto.ApiResponse;
import com.exam.common.security.UserPrincipal;
import com.exam.exam.dto.ExamDtos.*;
import com.exam.exam.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {
    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamDto>>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(examService.list(q, subject, status, principal)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(examService.getStats(principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamDto>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(examService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExamDto>> create(
            @Valid @RequestBody ExamRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ExamDto created = examService.create(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Examination created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamDto>> update(
            @PathVariable Long id,
            @Valid @RequestBody ExamRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Examination updated successfully",
                examService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        examService.delete(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Examination deleted successfully", null));
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<ExamDto>> assignQuestions(
            @PathVariable Long id,
            @RequestBody AssignQuestionsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Questions assigned successfully",
                examService.assignQuestions(id, request, principal)));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<ExamDto>> publish(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Examination published successfully",
                examService.publish(id, principal)));
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<ExamDto>> archive(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Examination archived successfully",
                examService.archive(id, principal)));
    }

    @GetMapping("/internal/{id}")
    public ResponseEntity<ApiResponse<InternalExamDto>> getInternal(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(examService.getInternalExam(id)));
    }
}
