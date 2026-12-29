package com.exam.assessment.repository;

import com.exam.assessment.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    Optional<ExamAttempt> findByExamIdAndStudentId(Long examId, Long studentId);
    List<ExamAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);
    List<ExamAttempt> findByExamIdOrderByStartedAtDesc(Long examId);
}
