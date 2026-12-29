package com.exam.auth.controller;

import com.exam.auth.dto.AuthDtos.AuditCreateRequest;
import com.exam.auth.entity.AuditLog;
import com.exam.auth.repository.UserRepository;
import com.exam.auth.service.AuthService;
import com.exam.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final AuthService authService;
    private final JdbcTemplate jdbcTemplate;

    public AdminController(UserRepository userRepository, AuthService authService, JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlatformStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalStudents", userRepository.countByRole_Name("ROLE_STUDENT"));
        stats.put("totalFaculty", userRepository.countByRole_Name("ROLE_FACULTY"));
        stats.put("totalAdmins", userRepository.countByRole_Name("ROLE_ADMIN"));
        stats.put("activeUsers", userRepository.countByActive(true));
        stats.put("inactiveUsers", userRepository.countByActive(false));

        stats.put("totalQuestions", safeCount("SELECT COUNT(*) FROM questions WHERE active = true"));
        stats.put("totalExams", safeCount("SELECT COUNT(*) FROM exams"));
        stats.put("publishedExams", safeCount("SELECT COUNT(*) FROM exams WHERE status = 'PUBLISHED'"));
        stats.put("draftExams", safeCount("SELECT COUNT(*) FROM exams WHERE status = 'DRAFT'"));
        stats.put("totalAttempts", safeCount("SELECT COUNT(*) FROM exam_attempts"));
        stats.put("totalResults", safeCount("SELECT COUNT(*) FROM results"));
        stats.put("passedResults", safeCount("SELECT COUNT(*) FROM results WHERE status = 'PASS'"));
        stats.put("averageScorePercentage", safeDouble("SELECT COALESCE(ROUND(AVG(percentage), 2), 0) FROM results"));

        long totalRes = (long) stats.get("totalResults");
        long passedRes = (long) stats.get("passedResults");
        stats.put("passPercentage", totalRes > 0 ? Math.round((passedRes * 10000.0) / totalRes) / 100.0 : 0.0);

        stats.put("recentActivities", authService.getRecentAuditLogs());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getRecentAuditLogs()));
    }

    @PostMapping("/internal/audit")
    public ResponseEntity<ApiResponse<Void>> recordInternalAudit(@RequestBody AuditCreateRequest req) {
        authService.recordAudit(req.userId(), req.userEmail(), req.userRole(),
                req.action(), req.entityType(), req.entityId(), req.details());
        return ResponseEntity.ok(ApiResponse.ok("Audit recorded", null));
    }

    private long safeCount(String sql) {
        try {
            Long val = jdbcTemplate.queryForObject(sql, Long.class);
            return val != null ? val : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private double safeDouble(String sql) {
        try {
            Double val = jdbcTemplate.queryForObject(sql, Double.class);
            return val != null ? val : 0.0;
        } catch (Exception e) {
            return 0.0;
        }
    }
}
