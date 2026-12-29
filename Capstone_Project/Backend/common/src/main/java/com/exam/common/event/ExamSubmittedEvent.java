package com.exam.common.event;

import java.time.LocalDateTime;

public class ExamSubmittedEvent {
    private Long attemptId;
    private Long examId;
    private String examTitle;
    private Long studentId;
    private boolean autoSubmitted;
    private LocalDateTime submittedAt;

    public ExamSubmittedEvent() {}

    public ExamSubmittedEvent(Long attemptId, Long examId, String examTitle, Long studentId,
                              boolean autoSubmitted, LocalDateTime submittedAt) {
        this.attemptId = attemptId;
        this.examId = examId;
        this.examTitle = examTitle;
        this.studentId = studentId;
        this.autoSubmitted = autoSubmitted;
        this.submittedAt = submittedAt;
    }

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public boolean isAutoSubmitted() { return autoSubmitted; }
    public void setAutoSubmitted(boolean autoSubmitted) { this.autoSubmitted = autoSubmitted; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
