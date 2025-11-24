package com.lms.application.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.lms.application.model.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.*;

@Component
public class DataStore {
    private static final String DATA_DIR = "lms-data";
    private static final String USERS_FILE = DATA_DIR + "/users.json";
    private static final String COURSES_FILE = DATA_DIR + "/courses.json";
    private static final String ASSIGNMENTS_FILE = DATA_DIR + "/assignments.json";
    private static final String QUIZZES_FILE = DATA_DIR + "/quizzes.json";
    private static final String ANALYTICS_FILE = DATA_DIR + "/analytics.json";
    private static final String TIMETABLE_FILE = DATA_DIR + "/timetable.json";

    private final ObjectMapper objectMapper;
    
    private List<User> users = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<Assignment> assignments = new ArrayList<>();
    private List<Quiz> quizzes = new ArrayList<>();
    private List<TimetableEntry> timetable = new ArrayList<>();
    private Analytics analytics;

    public DataStore() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @PostConstruct
    public void init() {
        System.out.println("========================================");
        System.out.println("LMS DataStore Initializing...");
        System.out.println("========================================");
        
        createDataDirectory();
        loadData();
        
        System.out.println("Users loaded: " + users.size());
        
        if (users.isEmpty()) {
            System.out.println("No users found - Creating default data...");
            initializeDefaultData();
        }
        
        System.out.println("----------------------------------------");
        System.out.println("Available Login Credentials:");
        for (User u : users) {
            System.out.println("  Email: " + u.getEmail() + " | Password: " + u.getPassword() + " | Role: " + u.getRole());
        }
        System.out.println("----------------------------------------");
        System.out.println("LMS DataStore Ready!");
        System.out.println("========================================");
    }

    private void createDataDirectory() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            System.out.println("Data directory created: " + created + " at " + dataDir.getAbsolutePath());
        } else {
            System.out.println("Data directory exists at: " + dataDir.getAbsolutePath());
        }
    }

    private void loadData() {
        users = loadFromFile(USERS_FILE, User[].class);
        courses = loadFromFile(COURSES_FILE, Course[].class);
        assignments = loadFromFile(ASSIGNMENTS_FILE, Assignment[].class);
        quizzes = loadFromFile(QUIZZES_FILE, Quiz[].class);
        timetable = loadFromFile(TIMETABLE_FILE, TimetableEntry[].class);
        analytics = loadAnalytics();
    }

    private <T> List<T> loadFromFile(String filename, Class<T[]> clazz) {
        File file = new File(filename);
        if (file.exists()) {
            try {
                T[] array = objectMapper.readValue(file, clazz);
                if (array != null) {
                    return new ArrayList<>(Arrays.asList(array));
                }
            } catch (IOException e) {
                System.err.println("Error loading " + filename + ": " + e.getMessage());
            }
        }
        return new ArrayList<>();
    }

    private Analytics loadAnalytics() {
        File file = new File(ANALYTICS_FILE);
        if (file.exists()) {
            try {
                return objectMapper.readValue(file, Analytics.class);
            } catch (IOException e) {
                System.err.println("Error loading analytics: " + e.getMessage());
            }
        }
        return calculateAnalytics();
    }

    private void saveToFile(String filename, Object data) {
        try {
            objectMapper.writeValue(new File(filename), data);
        } catch (IOException e) {
            System.err.println("Error saving to " + filename + ": " + e.getMessage());
        }
    }

    private void initializeDefaultData() {
        // Clear all data
        users.clear();
        courses.clear();
        assignments.clear();
        quizzes.clear();
        timetable.clear();

        // Create default users
        users.add(new User(1L, "Admin User", "admin@lms.com", "demo123", "admin"));
        users.add(new User(2L, "John Instructor", "instructor@lms.com", "demo123", "instructor"));
        users.add(new User(3L, "Jane Student", "student@lms.com", "demo123", "student"));
        users.add(new User(4L, "Mike Wilson", "mike@lms.com", "demo123", "student"));
        saveUsers();

        // Create default courses
        courses.add(new Course(1L, "Web Development", "Learn HTML, CSS, and JavaScript", 
            "Module 1: HTML Basics\nModule 2: CSS Styling\nModule 3: JavaScript Fundamentals", 
            2L, new ArrayList<>(Arrays.asList(3L, 4L)), 65));
        courses.add(new Course(2L, "Data Structures", "Master algorithms and data structures", 
            "Module 1: Arrays\nModule 2: Linked Lists\nModule 3: Trees and Graphs", 
            2L, new ArrayList<>(Arrays.asList(3L)), 45));
        courses.add(new Course(3L, "Database Management", "SQL and NoSQL databases", 
            "Module 1: SQL Basics\nModule 2: Advanced Queries\nModule 3: NoSQL Introduction", 
            2L, new ArrayList<>(Arrays.asList(4L)), 30));
        saveCourses();

        // Create default assignments
        assignments.add(new Assignment(1L, 1L, "Build a Portfolio Website", 
            "Create a personal portfolio using HTML, CSS, and JavaScript", "2025-12-20", new ArrayList<>()));
        assignments.add(new Assignment(2L, 1L, "JavaScript Calculator", 
            "Build a functional calculator using JavaScript", "2025-12-25", new ArrayList<>()));
        assignments.add(new Assignment(3L, 2L, "Array Manipulation", 
            "Solve 10 array problems from the problem set", "2025-12-22", new ArrayList<>()));
        assignments.add(new Assignment(4L, 3L, "Database Design", 
            "Design a database schema for an e-commerce platform", "2025-12-28", new ArrayList<>()));
        saveAssignments();

        // Create default quizzes
        quizzes.add(new Quiz(1L, 1L, "HTML & CSS Basics", 
            Arrays.asList("What does HTML stand for?", "What is the box model in CSS?", "Explain flexbox."), 30));
        quizzes.add(new Quiz(2L, 2L, "Array Concepts", 
            Arrays.asList("What is time complexity?", "Explain Big O notation.", "What is a dynamic array?"), 25));
        saveQuizzes();

        // Create default timetable
        timetable.add(new TimetableEntry(1L, 1L, "Monday", "09:00", "10:30", "Room 101"));
        timetable.add(new TimetableEntry(2L, 1L, "Wednesday", "09:00", "10:30", "Room 101"));
        timetable.add(new TimetableEntry(3L, 2L, "Tuesday", "11:00", "12:30", "Room 202"));
        timetable.add(new TimetableEntry(4L, 2L, "Thursday", "11:00", "12:30", "Room 202"));
        timetable.add(new TimetableEntry(5L, 3L, "Friday", "14:00", "15:30", "Lab 301"));
        saveTimetable();

        // Calculate and save analytics
        analytics = calculateAnalytics();
        saveAnalytics();

        System.out.println("Default data initialized successfully!");
    }

    // Reset all data to defaults
    public void resetAllData() {
        initializeDefaultData();
    }

    // ==================== Authentication ====================
    public User authenticate(String email, String password, String role) {
        System.out.println("Login attempt - Email: " + email + ", Role: " + role);
        
        if (email == null || password == null || role == null) {
            System.out.println("Login failed - null values provided");
            return null;
        }
        
        for (User user : users) {
            boolean emailMatch = email.trim().equalsIgnoreCase(user.getEmail().trim());
            boolean passMatch = password.equals(user.getPassword());
            boolean roleMatch = role.trim().equalsIgnoreCase(user.getRole().trim());
            
            if (emailMatch && passMatch && roleMatch) {
                System.out.println("Login successful for: " + email);
                return user;
            }
        }
        
        System.out.println("Login failed - no matching user found");
        return null;
    }

    // ==================== User Operations ====================
    public List<User> getUsers() { 
        return new ArrayList<>(users); 
    }
    
    public User getUserById(Long id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getUsersByRole(String role) {
        List<User> result = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().equalsIgnoreCase(role)) {
                result.add(user);
            }
        }
        return result;
    }
    
    public User addUser(User user) {
        Long newId = 1L;
        for (User u : users) {
            if (u.getId() >= newId) {
                newId = u.getId() + 1;
            }
        }
        user.setId(newId);
        users.add(user);
        saveUsers();
        updateAnalytics();
        return user;
    }
    
    public User updateUser(Long id, User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                User user = users.get(i);
                if (updatedUser.getName() != null) user.setName(updatedUser.getName());
                if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
                if (updatedUser.getRole() != null) user.setRole(updatedUser.getRole());
                if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                    user.setPassword(updatedUser.getPassword());
                }
                saveUsers();
                return user;
            }
        }
        return null;
    }
    
    public boolean deleteUser(Long id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.remove(i);
                saveUsers();
                updateAnalytics();
                return true;
            }
        }
        return false;
    }

    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        if (user != null && user.getPassword().equals(oldPassword)) {
            user.setPassword(newPassword);
            saveUsers();
            return true;
        }
        return false;
    }
    
    private void saveUsers() {
        saveToFile(USERS_FILE, users);
    }

    // ==================== Course Operations ====================
    public List<Course> getCourses() { 
        return new ArrayList<>(courses); 
    }
    
    public Course getCourseById(Long id) {
        for (Course course : courses) {
            if (course.getId().equals(id)) {
                return course;
            }
        }
        return null;
    }
    
    public List<Course> getCoursesByInstructor(Long instructorId) {
        List<Course> result = new ArrayList<>();
        for (Course course : courses) {
            if (course.getInstructorId() != null && course.getInstructorId().equals(instructorId)) {
                result.add(course);
            }
        }
        return result;
    }
    
    public List<Course> getCoursesByStudent(Long studentId) {
        List<Course> result = new ArrayList<>();
        for (Course course : courses) {
            if (course.getStudents() != null && course.getStudents().contains(studentId)) {
                result.add(course);
            }
        }
        return result;
    }

    public Course enrollStudent(Long courseId, Long studentId) {
        Course course = getCourseById(courseId);
        if (course != null) {
            if (course.getStudents() == null) {
                course.setStudents(new ArrayList<>());
            }
            if (!course.getStudents().contains(studentId)) {
                course.getStudents().add(studentId);
                saveCourses();
            }
        }
        return course;
    }

    public Course unenrollStudent(Long courseId, Long studentId) {
        Course course = getCourseById(courseId);
        if (course != null && course.getStudents() != null) {
            course.getStudents().remove(studentId);
            saveCourses();
        }
        return course;
    }
    
    public Course addCourse(Course course) {
        Long newId = 1L;
        for (Course c : courses) {
            if (c.getId() >= newId) {
                newId = c.getId() + 1;
            }
        }
        course.setId(newId);
        if (course.getStudents() == null) {
            course.setStudents(new ArrayList<>());
        }
        if (course.getProgress() == null) {
            course.setProgress(0);
        }
        courses.add(course);
        saveCourses();
        updateAnalytics();
        return course;
    }
    
    public Course updateCourse(Long id, Course updatedCourse) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(id)) {
                Course course = courses.get(i);
                if (updatedCourse.getTitle() != null) course.setTitle(updatedCourse.getTitle());
                if (updatedCourse.getDescription() != null) course.setDescription(updatedCourse.getDescription());
                if (updatedCourse.getSyllabus() != null) course.setSyllabus(updatedCourse.getSyllabus());
                if (updatedCourse.getInstructorId() != null) course.setInstructorId(updatedCourse.getInstructorId());
                if (updatedCourse.getStudents() != null) course.setStudents(updatedCourse.getStudents());
                if (updatedCourse.getProgress() != null) course.setProgress(updatedCourse.getProgress());
                saveCourses();
                return course;
            }
        }
        return null;
    }
    
    public boolean deleteCourse(Long id) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(id)) {
                courses.remove(i);
                saveCourses();
                updateAnalytics();
                return true;
            }
        }
        return false;
    }
    
    private void saveCourses() {
        saveToFile(COURSES_FILE, courses);
    }

    // ==================== Assignment Operations ====================
    public List<Assignment> getAssignments() { 
        return new ArrayList<>(assignments); 
    }
    
    public Assignment getAssignmentById(Long id) {
        for (Assignment assignment : assignments) {
            if (assignment.getId().equals(id)) {
                return assignment;
            }
        }
        return null;
    }
    
    public List<Assignment> getAssignmentsByCourse(Long courseId) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment assignment : assignments) {
            if (assignment.getCourseId().equals(courseId)) {
                result.add(assignment);
            }
        }
        return result;
    }

    public List<Assignment> getAssignmentsForStudent(Long studentId) {
        List<Assignment> result = new ArrayList<>();
        List<Course> studentCourses = getCoursesByStudent(studentId);
        for (Course course : studentCourses) {
            result.addAll(getAssignmentsByCourse(course.getId()));
        }
        return result;
    }
    
    public Assignment addAssignment(Assignment assignment) {
        Long newId = 1L;
        for (Assignment a : assignments) {
            if (a.getId() >= newId) {
                newId = a.getId() + 1;
            }
        }
        assignment.setId(newId);
        if (assignment.getSubmissions() == null) {
            assignment.setSubmissions(new ArrayList<>());
        }
        assignments.add(assignment);
        saveAssignments();
        updateAnalytics();
        return assignment;
    }
    
    public Assignment updateAssignment(Long id, Assignment updatedAssignment) {
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId().equals(id)) {
                Assignment assignment = assignments.get(i);
                if (updatedAssignment.getTitle() != null) assignment.setTitle(updatedAssignment.getTitle());
                if (updatedAssignment.getDescription() != null) assignment.setDescription(updatedAssignment.getDescription());
                if (updatedAssignment.getDueDate() != null) assignment.setDueDate(updatedAssignment.getDueDate());
                if (updatedAssignment.getSubmissions() != null) assignment.setSubmissions(updatedAssignment.getSubmissions());
                saveAssignments();
                return assignment;
            }
        }
        return null;
    }
    
    public Assignment submitAssignment(Long assignmentId, Submission submission) {
        Assignment assignment = getAssignmentById(assignmentId);
        if (assignment != null) {
            if (assignment.getSubmissions() == null) {
                assignment.setSubmissions(new ArrayList<>());
            }
            // Check if student already submitted - update if exists
            boolean found = false;
            for (int i = 0; i < assignment.getSubmissions().size(); i++) {
                if (assignment.getSubmissions().get(i).getStudentId().equals(submission.getStudentId())) {
                    assignment.getSubmissions().set(i, submission);
                    found = true;
                    break;
                }
            }
            if (!found) {
                assignment.getSubmissions().add(submission);
            }
            saveAssignments();
        }
        return assignment;
    }
    
    public Assignment gradeSubmission(Long assignmentId, Long studentId, Double grade, String feedback) {
        Assignment assignment = getAssignmentById(assignmentId);
        if (assignment != null && assignment.getSubmissions() != null) {
            for (Submission sub : assignment.getSubmissions()) {
                if (sub.getStudentId().equals(studentId)) {
                    sub.setGrade(grade);
                    sub.setFeedback(feedback);
                    break;
                }
            }
            saveAssignments();
        }
        return assignment;
    }
    
    public boolean deleteAssignment(Long id) {
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId().equals(id)) {
                assignments.remove(i);
                saveAssignments();
                updateAnalytics();
                return true;
            }
        }
        return false;
    }
    
    private void saveAssignments() {
        saveToFile(ASSIGNMENTS_FILE, assignments);
    }

    // ==================== Quiz Operations ====================
    public List<Quiz> getQuizzes() { 
        return new ArrayList<>(quizzes); 
    }
    
    public Quiz getQuizById(Long id) {
        for (Quiz quiz : quizzes) {
            if (quiz.getId().equals(id)) {
                return quiz;
            }
        }
        return null;
    }

    public List<Quiz> getQuizzesByCourse(Long courseId) {
        List<Quiz> result = new ArrayList<>();
        for (Quiz quiz : quizzes) {
            if (quiz.getCourseId().equals(courseId)) {
                result.add(quiz);
            }
        }
        return result;
    }
    
    public Quiz addQuiz(Quiz quiz) {
        Long newId = 1L;
        for (Quiz q : quizzes) {
            if (q.getId() >= newId) {
                newId = q.getId() + 1;
            }
        }
        quiz.setId(newId);
        quizzes.add(quiz);
        saveQuizzes();
        return quiz;
    }

    public Quiz updateQuiz(Long id, Quiz updatedQuiz) {
        for (int i = 0; i < quizzes.size(); i++) {
            if (quizzes.get(i).getId().equals(id)) {
                Quiz quiz = quizzes.get(i);
                if (updatedQuiz.getTitle() != null) quiz.setTitle(updatedQuiz.getTitle());
                if (updatedQuiz.getQuestions() != null) quiz.setQuestions(updatedQuiz.getQuestions());
                if (updatedQuiz.getTotalMarks() != null) quiz.setTotalMarks(updatedQuiz.getTotalMarks());
                saveQuizzes();
                return quiz;
            }
        }
        return null;
    }
    
    public boolean deleteQuiz(Long id) {
        for (int i = 0; i < quizzes.size(); i++) {
            if (quizzes.get(i).getId().equals(id)) {
                quizzes.remove(i);
                saveQuizzes();
                return true;
            }
        }
        return false;
    }
    
    private void saveQuizzes() {
        saveToFile(QUIZZES_FILE, quizzes);
    }

    // ==================== Timetable Operations ====================
    public List<TimetableEntry> getTimetable() {
        List<TimetableEntry> result = new ArrayList<>();
        for (TimetableEntry entry : timetable) {
            enrichTimetableEntry(entry);
            result.add(entry);
        }
        return result;
    }

    private void enrichTimetableEntry(TimetableEntry entry) {
        Course course = getCourseById(entry.getCourseId());
        if (course != null) {
            entry.setCourseTitle(course.getTitle());
        }
    }

    public TimetableEntry getTimetableEntryById(Long id) {
        for (TimetableEntry entry : timetable) {
            if (entry.getId().equals(id)) {
                enrichTimetableEntry(entry);
                return entry;
            }
        }
        return null;
    }
    
    public List<TimetableEntry> getTimetableByCourse(Long courseId) {
        List<TimetableEntry> result = new ArrayList<>();
        for (TimetableEntry entry : timetable) {
            if (entry.getCourseId().equals(courseId)) {
                enrichTimetableEntry(entry);
                result.add(entry);
            }
        }
        return result;
    }

    public List<TimetableEntry> getTimetableByStudent(Long studentId) {
        List<TimetableEntry> result = new ArrayList<>();
        List<Course> studentCourses = getCoursesByStudent(studentId);
        for (TimetableEntry entry : timetable) {
            for (Course course : studentCourses) {
                if (entry.getCourseId().equals(course.getId())) {
                    enrichTimetableEntry(entry);
                    result.add(entry);
                    break;
                }
            }
        }
        return result;
    }

    public List<TimetableEntry> getTimetableByInstructor(Long instructorId) {
        List<TimetableEntry> result = new ArrayList<>();
        List<Course> instructorCourses = getCoursesByInstructor(instructorId);
        for (TimetableEntry entry : timetable) {
            for (Course course : instructorCourses) {
                if (entry.getCourseId().equals(course.getId())) {
                    enrichTimetableEntry(entry);
                    result.add(entry);
                    break;
                }
            }
        }
        return result;
    }

    public TimetableEntry addTimetableEntry(TimetableEntry entry) {
        Long newId = 1L;
        for (TimetableEntry t : timetable) {
            if (t.getId() >= newId) {
                newId = t.getId() + 1;
            }
        }
        entry.setId(newId);
        timetable.add(entry);
        saveTimetable();
        enrichTimetableEntry(entry);
        return entry;
    }

    public TimetableEntry updateTimetableEntry(Long id, TimetableEntry updatedEntry) {
        for (int i = 0; i < timetable.size(); i++) {
            if (timetable.get(i).getId().equals(id)) {
                updatedEntry.setId(id);
                timetable.set(i, updatedEntry);
                saveTimetable();
                enrichTimetableEntry(updatedEntry);
                return updatedEntry;
            }
        }
        return null;
    }

    public boolean deleteTimetableEntry(Long id) {
        for (int i = 0; i < timetable.size(); i++) {
            if (timetable.get(i).getId().equals(id)) {
                timetable.remove(i);
                saveTimetable();
                return true;
            }
        }
        return false;
    }

    private void saveTimetable() {
        saveToFile(TIMETABLE_FILE, timetable);
    }

    // ==================== Analytics Operations ====================
    public Analytics getAnalytics() {
        return analytics;
    }
    
    private Analytics calculateAnalytics() {
        int totalUsers = users.size();
        int totalCourses = courses.size();
        int totalAssignments = assignments.size();
        int activeStudents = 0;
        for (User user : users) {
            if ("student".equalsIgnoreCase(user.getRole())) {
                activeStudents++;
            }
        }
        return new Analytics(totalUsers, totalCourses, totalAssignments, activeStudents);
    }
    
    private void updateAnalytics() {
        analytics = calculateAnalytics();
        saveAnalytics();
    }
    
    private void saveAnalytics() {
        saveToFile(ANALYTICS_FILE, analytics);
    }
}