package com.lms.application.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Quiz {
    private Long id;
    private Long courseId;
    private String title;
    private List<String> questions = new ArrayList<>();
    private Integer totalMarks;

    // Constructors
    public Quiz() {}

    public Quiz(Long id, Long courseId, String title, List<String> questions, Integer totalMarks) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.questions = questions != null ? questions : new ArrayList<>();
        this.totalMarks = totalMarks;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getQuestions() { return questions; }
    public void setQuestions(List<String> questions) { this.questions = questions; }
    public Integer getTotalMarks() { return totalMarks; }
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }
}