package com.exam.exam.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "exam_questions")
public class ExamQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "marks_override", precision = 6, scale = 2)
    private BigDecimal marksOverride;

    public ExamQuestion() {}
    public ExamQuestion(Exam exam, Long questionId, Integer displayOrder, BigDecimal marksOverride) {
        this.exam = exam;
        this.questionId = questionId;
        this.displayOrder = displayOrder;
        this.marksOverride = marksOverride;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public BigDecimal getMarksOverride() { return marksOverride; }
    public void setMarksOverride(BigDecimal marksOverride) { this.marksOverride = marksOverride; }
}
