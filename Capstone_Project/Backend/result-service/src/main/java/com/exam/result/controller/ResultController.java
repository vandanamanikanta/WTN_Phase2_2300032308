package com.exam.result.controller;

import com.exam.common.dto.ApiResponse;
import com.exam.common.security.UserPrincipal;
import com.exam.result.dto.ResultDtos.*;
import com.exam.result.service.ResultService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/results")
public class ResultController {
    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @PostMapping("/internal")
    public ResponseEntity<ApiResponse<ResultDto>> saveInternal(@RequestBody CreateResultRequest request) {
        ResultDto saved = resultService.saveInternal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Result recorded", saved));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ResultDto>>> myResults(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getMyResults(principal)));
    }

    @GetMapping("/platform-stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> platformStats() {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getPlatformStats()));
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<ApiResponse<List<ResultDto>>> byExam(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getByExam(examId, principal)));
    }

    @GetMapping("/exam/{examId}/analytics")
    public ResponseEntity<ApiResponse<ExamAnalyticsDto>> analytics(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getExamAnalytics(examId, principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResultDto>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getById(id, principal)));
    }
}
