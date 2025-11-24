package com.lms.application.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Analytics {
    private Integer totalUsers;
    private Integer totalCourses;
    private Integer totalAssignments;
    private Integer activeStudents;

    // Constructors
    public Analytics() {}

    public Analytics(Integer totalUsers, Integer totalCourses, Integer totalAssignments, Integer activeStudents) {
        this.totalUsers = totalUsers;
        this.totalCourses = totalCourses;
        this.totalAssignments = totalAssignments;
        this.activeStudents = activeStudents;
    }

    // Getters and Setters
    public Integer getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Integer totalUsers) { this.totalUsers = totalUsers; }
    public Integer getTotalCourses() { return totalCourses; }
    public void setTotalCourses(Integer totalCourses) { this.totalCourses = totalCourses; }
    public Integer getTotalAssignments() { return totalAssignments; }
    public void setTotalAssignments(Integer totalAssignments) { this.totalAssignments = totalAssignments; }
    public Integer getActiveStudents() { return activeStudents; }
    public void setActiveStudents(Integer activeStudents) { this.activeStudents = activeStudents; }
}