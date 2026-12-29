package com.exam.assessment.controller;

import com.exam.assessment.dto.AssessmentDtos.*;
import com.exam.assessment.service.AssessmentService;
import com.exam.common.dto.ApiResponse;
import com.exam.common.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class AssessmentController {
    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping("/start/{examId}")
    public ResponseEntity<ApiResponse<AttemptSessionDto>> start(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Examination session ready",
                assessmentService.startOrResume(examId, principal)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AttemptSummaryDto>>> myAttempts(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(assessmentService.getMyAttempts(principal)));
    }

    @GetMapping("/{attemptId}")
    public ResponseEntity<ApiResponse<AttemptSessionDto>> getSession(
            @PathVariable Long attemptId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(assessmentService.getSession(attemptId, principal)));
    }

    @PutMapping("/{attemptId}/answers")
    public ResponseEntity<ApiResponse<Map<String, Object>>> saveAnswer(
            @PathVariable Long attemptId,
            @RequestBody SaveAnswerRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Answer saved",
                assessmentService.saveAnswer(attemptId, request, principal)));
    }

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<ApiResponse<SubmitResponseDto>> submit(
            @PathVariable Long attemptId,
            @RequestBody(required = false) SubmitAttemptRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Examination submitted and evaluated",
                assessmentService.submit(attemptId, request, principal)));
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<ApiResponse<List<AttemptSummaryDto>>> byExam(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(assessmentService.getAttemptsByExam(examId, principal)));
    }

    @GetMapping("/internal/{attemptId}/review")
    public ResponseEntity<ApiResponse<List<SavedAnswerDto>>> internalReview(@PathVariable Long attemptId) {
        return ResponseEntity.ok(ApiResponse.ok(assessmentService.getInternalReview(attemptId)));
    }
}
