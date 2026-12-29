package com.exam.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ResultGeneratedEvent {
    private Long resultId;
    private Long attemptId;
    private Long examId;
    private String examTitle;
    private Long studentId;
    private BigDecimal obtainedMarks;
    private BigDecimal totalMarks;
    private BigDecimal percentage;
    private String status;
    private LocalDateTime evaluatedAt;

    public ResultGeneratedEvent() {}

    public ResultGeneratedEvent(Long resultId, Long attemptId, Long examId, String examTitle,
                                Long studentId, BigDecimal obtainedMarks, BigDecimal totalMarks,
                                BigDecimal percentage, String status, LocalDateTime evaluatedAt) {
        this.resultId = resultId;
        this.attemptId = attemptId;
        this.examId = examId;
        this.examTitle = examTitle;
        this.studentId = studentId;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.percentage = percentage;
        this.status = status;
        this.evaluatedAt = evaluatedAt;
    }

    public Long getResultId() { return resultId; }
    public void setResultId(Long resultId) { this.resultId = resultId; }
    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public BigDecimal getObtainedMarks() { return obtainedMarks; }
    public void setObtainedMarks(BigDecimal obtainedMarks) { this.obtainedMarks = obtainedMarks; }
    public BigDecimal getTotalMarks() { return totalMarks; }
    public void setTotalMarks(BigDecimal totalMarks) { this.totalMarks = totalMarks; }
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}
