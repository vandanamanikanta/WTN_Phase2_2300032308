package com.exam.exam.client;

import com.exam.common.dto.ApiResponse;
import com.exam.exam.dto.ExamDtos.BatchIdsRequest;
import com.exam.exam.dto.ExamDtos.QuestionSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "question-service", url = "${app.services.question-url}")
public interface QuestionClient {
    @PostMapping("/api/questions/internal/batch")
    ApiResponse<List<QuestionSummary>> getQuestionsBatch(
            @RequestHeader("X-Internal-Service-Key") String internalKey,
            @RequestBody BatchIdsRequest request);
}
