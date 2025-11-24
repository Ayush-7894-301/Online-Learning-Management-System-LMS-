# Learning Management System (LMS) Application

## 📌 Project Overview

This Learning Management System (LMS) is a Spring Boot–based web application designed to manage courses, assignments, quizzes, students, instructors, and analytics in an educational environment.

The system uses JSON files as a data source instead of a database, making it lightweight and beginner-friendly.

---

## ✨ Key Features

✔ User Authentication (Admin, Instructor, Student)
✔ Course Management
✔ Assignment Management with Submissions
✔ Quiz Handling
✔ Timetable View
✔ Dashboard Analytics (Total users, courses, active students)
✔ Role-Based Access Through REST API
✔ CORS Enabled for Frontend Integration

---

## 🧩 Tech Stack

| Layer             | Technology                 |
| ----------------- | -------------------------- |
| Backend Framework | Spring Boot 3.x            |
| Build Tool        | Maven                      |
| Data Handling     | JSON Files (Local Storage) |
| Server            | Embedded Apache Tomcat     |
| Language          | Java 17+                   |

---

## 📂 Folder Structure Explained

```
aaaaa/
│
├── index.html                      → Project Landing Page
│
└── lms-application/
    ├── pom.xml                     → Maven Dependencies & Config
    ├── src/
    │   ├── main/java/com/lms/application/
    │   │   ├── LmsApplication.java → Spring Boot Main Class
    │   │   ├── controller/
    │   │   │   └── LmsController.java → REST Endpoints
    │   │   ├── model/              → Data Models (POJO)
    │   │   │   ├── User.java
    │   │   │   ├── Course.java
    │   │   │   ├── Assignment.java
    │   │   │   ├── Submission.java
    │   │   │   ├── Quiz.java
    │   │   │   ├── TimetableEntry.java
    │   │   │   └── Analytics.java
    │   │   ├── storage/
    │   │   │   └── DataStore.java  → CRUD JSON Operations
    │   │
    │   ├── resources/
    │   │   ├── application.properties
    │   │   └── static/web UI (if any)
    │
    ├── lms-data/
    │   ├── users.json
    │   ├── courses.json
    │   ├── assignments.json
    │   ├── quizzes.json
    │   ├── timetable.json
    │   └── analytics.json
    │
    └── target/                     → Compiled JAR Output
```

---

## 🔌 REST API Endpoints Summary

| Method | Endpoint           | Description        |
| ------ | ------------------ | ------------------ |
| POST   | `/api/login`       | Authenticate User  |
| GET    | `/api/users`       | Fetch All Users    |
| GET    | `/api/courses`     | List Courses       |
| POST   | `/api/assignments` | Add New Assignment |
| GET    | `/api/quizzes`     | Fetch Quizzes      |
| GET    | `/api/analytics`   | Dashboard Stats    |
| GET    | `/api/timetable`   | Retrieve Timetable |

> More CRUD operations available via controller.

---

## 🚀 How to Run the Project

### ✅ Requirements

* Java JDK 17 or later
* Maven 3.8+

### ▶️ Start the Application

```sh
cd aaaaa/lms-application
mvn clean install
mvn spring-boot:run
```

or Run the JAR directly:

```sh
cd target
java -jar lms-application-1.0.0.jar
```

### 🖥 Access API

Once running, visit:

```
http://localhost:8080/api
```

You can use Postman / Frontend UI to test APIs.

---

## 🤝 Contribution Guidelines

* Use Feature Branch Workflow
* Follow Clean Code Practices
* Maintain JSON Structure Consistency

---

## 🛠 Future Improvements

🔹 Add MySQL/PostgreSQL database support
🔹 UI enhancements with React/Angular
🔹 Admin Dashboard authentication with JWT
🔹 Attendance tracking improvements

---

## 📜 License

This project is made for educational purpose only by **Ayush Kumar**.

---

💡 *Feel free to enhance and expand as per your learning!*
