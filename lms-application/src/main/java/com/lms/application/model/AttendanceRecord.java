// src/main/java/com/lms/application/model/AttendanceRecord.java
package com.lms.application.model;

import java.time.LocalDate;

public class AttendanceRecord {
    private Long studentId;
    private Long courseId;
    private LocalDate date;
    private String status; // e.g., "Present", "Absent"

    // Constructors, Getters, and Setters
}