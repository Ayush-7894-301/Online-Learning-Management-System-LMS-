package com.lms.application.controller;

import com.lms.application.model.*;
import com.lms.application.storage.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LmsController {

    @Autowired
    private DataStore dataStore;

    // ==================== Authentication ====================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        String role = credentials.get("role");
        
        User user = dataStore.authenticate(email, password, role);
        if (user != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", user);
            return ResponseEntity.ok(response);
        }
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("message", "Invalid credentials");
        return ResponseEntity.status(401).body(error);
    }

    // ==================== User Management ====================
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers(@RequestParam(required = false) String role) {
        if (role != null) {
            return ResponseEntity.ok(dataStore.getUsersByRole(role));
        }
        return ResponseEntity.ok(dataStore.getUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        User user = dataStore.getUserById(id);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        User user = dataStore.getUserById(id);
        if (user != null) {
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("name", user.getName());
            profile.put("email", user.getEmail());
            profile.put("role", user.getRole());
            
            if ("student".equals(user.getRole())) {
                profile.put("enrolledCourses", dataStore.getCoursesByStudent(id));
                profile.put("assignments", dataStore.getAssignmentsForStudent(id));
            } else if ("instructor".equals(user.getRole())) {
                profile.put("teachingCourses", dataStore.getCoursesByInstructor(id));
            }
            
            return ResponseEntity.ok(profile);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable Long id, @RequestBody Map<String, String> data) {
        User user = dataStore.getUserById(id);
        if (user != null) {
            if (data.get("name") != null) user.setName(data.get("name"));
            if (data.get("email") != null) user.setEmail(data.get("email"));
            User updated = dataStore.updateUser(id, user);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", updated);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(dataStore.addUser(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updated = dataStore.updateUser(id, user);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (dataStore.deleteUser(id)) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/users/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody Map<String, String> data) {
        boolean success = dataStore.changePassword(id, data.get("oldPassword"), data.get("newPassword"));
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("success", true);
            response.put("message", "Password updated");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Invalid password");
        return ResponseEntity.badRequest().body(response);
    }

    // ==================== Course Management ====================
    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getCourses(
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) Long studentId) {
        if (instructorId != null) return ResponseEntity.ok(dataStore.getCoursesByInstructor(instructorId));
        if (studentId != null) return ResponseEntity.ok(dataStore.getCoursesByStudent(studentId));
        return ResponseEntity.ok(dataStore.getCourses());
    }

    @GetMapping("/courses/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {
        Course course = dataStore.getCourseById(id);
        return course != null ? ResponseEntity.ok(course) : ResponseEntity.notFound().build();
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.ok(dataStore.addCourse(course));
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        Course updated = dataStore.updateCourse(id, course);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (dataStore.deleteCourse(id)) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/courses/{id}/enroll")
    public ResponseEntity<?> enrollStudent(@PathVariable Long id, @RequestBody Map<String, Long> data) {
        Course course = dataStore.enrollStudent(id, data.get("studentId"));
        return course != null ? ResponseEntity.ok(course) : ResponseEntity.notFound().build();
    }

    @PostMapping("/courses/{id}/unenroll")
    public ResponseEntity<?> unenrollStudent(@PathVariable Long id, @RequestBody Map<String, Long> data) {
        Course course = dataStore.unenrollStudent(id, data.get("studentId"));
        return course != null ? ResponseEntity.ok(course) : ResponseEntity.notFound().build();
    }

    // ==================== Assignment Management ====================
    @GetMapping("/assignments")
    public ResponseEntity<List<Assignment>> getAssignments(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId) {
        if (courseId != null) return ResponseEntity.ok(dataStore.getAssignmentsByCourse(courseId));
        if (studentId != null) return ResponseEntity.ok(dataStore.getAssignmentsForStudent(studentId));
        return ResponseEntity.ok(dataStore.getAssignments());
    }

    @GetMapping("/assignments/{id}")
    public ResponseEntity<?> getAssignmentById(@PathVariable Long id) {
        Assignment a = dataStore.getAssignmentById(id);
        return a != null ? ResponseEntity.ok(a) : ResponseEntity.notFound().build();
    }

    @PostMapping("/assignments")
    public ResponseEntity<Assignment> createAssignment(@RequestBody Assignment assignment) {
        return ResponseEntity.ok(dataStore.addAssignment(assignment));
    }

    @PutMapping("/assignments/{id}")
    public ResponseEntity<?> updateAssignment(@PathVariable Long id, @RequestBody Assignment assignment) {
        Assignment updated = dataStore.updateAssignment(id, assignment);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<?> deleteAssignment(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (dataStore.deleteAssignment(id)) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/assignments/{id}/submit")
    public ResponseEntity<?> submitAssignment(@PathVariable Long id, @RequestBody Submission submission) {
        Assignment a = dataStore.submitAssignment(id, submission);
        if (a != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("assignment", a);
            response.put("message", "Assignment submitted successfully");
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/assignments/{aId}/submission/{studentId}")
    public ResponseEntity<?> getSubmission(@PathVariable Long aId, @PathVariable Long studentId) {
        Assignment a = dataStore.getAssignmentById(aId);
        if (a != null) {
            for (Submission sub : a.getSubmissions()) {
                if (sub.getStudentId().equals(studentId)) {
                    return ResponseEntity.ok(sub);
                }
            }
            Map<String, Object> response = new HashMap<>();
            response.put("submitted", false);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/assignments/{aId}/grade/{studentId}")
    public ResponseEntity<?> gradeSubmission(
            @PathVariable Long aId, @PathVariable Long studentId, @RequestBody Map<String, Object> data) {
        Double grade = data.get("grade") != null ? Double.parseDouble(data.get("grade").toString()) : null;
        String feedback = (String) data.get("feedback");
        Assignment a = dataStore.gradeSubmission(aId, studentId, grade, feedback);
        return a != null ? ResponseEntity.ok(a) : ResponseEntity.notFound().build();
    }

    // ==================== Quiz Management ====================
    @GetMapping("/quizzes")
    public ResponseEntity<List<Quiz>> getQuizzes(@RequestParam(required = false) Long courseId) {
        if (courseId != null) return ResponseEntity.ok(dataStore.getQuizzesByCourse(courseId));
        return ResponseEntity.ok(dataStore.getQuizzes());
    }

    @GetMapping("/quizzes/{id}")
    public ResponseEntity<?> getQuizById(@PathVariable Long id) {
        Quiz quiz = dataStore.getQuizById(id);
        return quiz != null ? ResponseEntity.ok(quiz) : ResponseEntity.notFound().build();
    }

    @PostMapping("/quizzes")
    public ResponseEntity<Quiz> createQuiz(@RequestBody Quiz quiz) {
        return ResponseEntity.ok(dataStore.addQuiz(quiz));
    }

    @PutMapping("/quizzes/{id}")
    public ResponseEntity<?> updateQuiz(@PathVariable Long id, @RequestBody Quiz quiz) {
        Quiz updated = dataStore.updateQuiz(id, quiz);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/quizzes/{id}")
    public ResponseEntity<?> deleteQuiz(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (dataStore.deleteQuiz(id)) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Timetable Management ====================
    @GetMapping("/timetable")
    public ResponseEntity<List<TimetableEntry>> getTimetable(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long instructorId) {
        if (courseId != null) return ResponseEntity.ok(dataStore.getTimetableByCourse(courseId));
        if (studentId != null) return ResponseEntity.ok(dataStore.getTimetableByStudent(studentId));
        if (instructorId != null) return ResponseEntity.ok(dataStore.getTimetableByInstructor(instructorId));
        return ResponseEntity.ok(dataStore.getTimetable());
    }

    @GetMapping("/timetable/{id}")
    public ResponseEntity<?> getTimetableEntryById(@PathVariable Long id) {
        TimetableEntry entry = dataStore.getTimetableEntryById(id);
        return entry != null ? ResponseEntity.ok(entry) : ResponseEntity.notFound().build();
    }

    @PostMapping("/timetable")
    public ResponseEntity<TimetableEntry> createTimetableEntry(@RequestBody TimetableEntry entry) {
        return ResponseEntity.ok(dataStore.addTimetableEntry(entry));
    }

    @PutMapping("/timetable/{id}")
    public ResponseEntity<?> updateTimetableEntry(@PathVariable Long id, @RequestBody TimetableEntry entry) {
        TimetableEntry updated = dataStore.updateTimetableEntry(id, entry);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/timetable/{id}")
    public ResponseEntity<?> deleteTimetableEntry(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        if (dataStore.deleteTimetableEntry(id)) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Analytics ====================
    @GetMapping("/analytics")
    public ResponseEntity<Analytics> getAnalytics() {
        return ResponseEntity.ok(dataStore.getAnalytics());
    }

    // ==================== Debug/Reset Endpoints ====================
    @GetMapping("/debug/users")
    public ResponseEntity<?> debugUsers() {
        return ResponseEntity.ok(dataStore.getUsers());
    }

    @PostMapping("/reset-data")
    public ResponseEntity<?> resetData() {
        dataStore.resetAllData();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "All data has been reset to defaults");
        return ResponseEntity.ok(response);
    }

    // ==================== Health Check ====================
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "LMS API is running");
        return ResponseEntity.ok(response);
    }
}