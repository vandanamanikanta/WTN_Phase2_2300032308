package com.exam.exam.repository;

import com.exam.exam.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    long countByStatus(Exam.ExamStatus status);
    long countByCreatedBy(Long createdBy);
    long countByCreatedByAndStatus(Long createdBy, Exam.ExamStatus status);

    @Query("""
        SELECT e FROM Exam e
        WHERE (:ownerId IS NULL OR e.createdBy = :ownerId)
          AND (:status IS NULL OR e.status = :status)
          AND (:subject IS NULL OR :subject = '' OR LOWER(e.subject) = LOWER(:subject))
          AND (:q IS NULL OR :q = '' OR
               LOWER(e.title) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(e.subject) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY e.startTime DESC
        """)
    List<Exam> search(@Param("ownerId") Long ownerId,
                      @Param("status") Exam.ExamStatus status,
                      @Param("subject") String subject,
                      @Param("q") String q);
}
