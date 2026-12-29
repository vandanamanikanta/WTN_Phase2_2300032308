package com.exam.question.repository;

import com.exam.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    long countByActiveTrue();
    long countByCreatedByAndActiveTrue(Long createdBy);

    @Query("SELECT DISTINCT q.subject FROM Question q WHERE q.active = true ORDER BY q.subject ASC")
    List<String> findDistinctSubjects();

    @Query("""
        SELECT q FROM Question q
        WHERE q.active = true
          AND (:ownerId IS NULL OR q.createdBy = :ownerId)
          AND (:subject IS NULL OR :subject = '' OR LOWER(q.subject) = LOWER(:subject))
          AND (:difficulty IS NULL OR q.difficulty = :difficulty)
          AND (:type IS NULL OR q.questionType = :type)
          AND (:q IS NULL OR :q = '' OR
               LOWER(q.questionText) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(q.topic) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(q.subject) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY q.createdAt DESC
        """)
    List<Question> search(@Param("ownerId") Long ownerId,
                          @Param("subject") String subject,
                          @Param("difficulty") Question.Difficulty difficulty,
                          @Param("type") Question.QuestionType type,
                          @Param("q") String q);

    List<Question> findByIdInAndActiveTrue(List<Long> ids);
}
