package com.lms.application.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Submission {
    private Long studentId;
    private String content;
    private Double grade;
    private String feedback;
    private String submittedAt;
    private String status; // "submitted", "graded", "late"

    // Constructors
    public Submission() {}

    public Submission(Long studentId, String content, Double grade, String feedback) {
        this.studentId = studentId;
        this.content = content;
        this.grade = grade;
        this.feedback = feedback;
        this.submittedAt = java.time.LocalDateTime.now().toString();
        this.status = "submitted";
    }

    public Submission(Long studentId, String content, Double grade, String feedback, 
                      String submittedAt, String status) {
        this.studentId = studentId;
        this.content = content;
        this.grade = grade;
        this.feedback = feedback;
        this.submittedAt = submittedAt;
        this.status = status;
    }

    // Getters and Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) { 
        this.grade = grade;
        if (grade != null) {
            this.status = "graded";
        }
    }
    
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}