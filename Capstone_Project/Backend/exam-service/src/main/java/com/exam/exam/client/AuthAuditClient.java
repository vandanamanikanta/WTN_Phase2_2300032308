package com.exam.exam.client;

import com.exam.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "auth-service", url = "${app.services.auth-url}")
public interface AuthAuditClient {
    @PostMapping("/api/admin/internal/audit")
    ApiResponse<Void> recordAudit(
            @RequestHeader("X-Internal-Service-Key") String internalKey,
            @RequestBody Map<String, Object> payload);
}
