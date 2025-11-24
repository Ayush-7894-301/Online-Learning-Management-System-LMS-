package com.lms.application.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Course {
    private Long id;
    private String title;
    private String description;
    private String syllabus;
    private Long instructorId;
    private List<Long> students = new ArrayList<>();
    private Integer progress = 0;

    // Constructors
    public Course() {}

    public Course(Long id, String title, String description, String syllabus, 
                  Long instructorId, List<Long> students, Integer progress) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.syllabus = syllabus;
        this.instructorId = instructorId;
        this.students = students != null ? students : new ArrayList<>();
        this.progress = progress != null ? progress : 0;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSyllabus() { return syllabus; }
    public void setSyllabus(String syllabus) { this.syllabus = syllabus; }
    public Long getInstructorId() { return instructorId; }
    public void setInstructorId(Long instructorId) { this.instructorId = instructorId; }
    public List<Long> getStudents() { return students; }
    public void setStudents(List<Long> students) { this.students = students; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
}