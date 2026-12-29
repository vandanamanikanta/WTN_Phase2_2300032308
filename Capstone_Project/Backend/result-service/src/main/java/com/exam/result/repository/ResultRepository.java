package com.exam.result.repository;

import com.exam.result.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {
    Optional<Result> findByAttemptId(Long attemptId);
    List<Result> findByStudentIdOrderByEvaluatedAtDesc(Long studentId);
    List<Result> findByExamIdOrderByPercentageDesc(Long examId);
    long countByStatus(Result.ResultStatus status);
}
