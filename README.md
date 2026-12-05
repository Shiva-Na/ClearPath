# 🎓 ClearPath

### Intelligent Academic Analytics & Backlog Recovery Platform

\<p align="center">   \<strong>Turning Academic Challenges into Actionable Recovery Plans.\</strong> \</p>

\<p align="center">   \<img src="[https://img.shields.io/badge/Java-21-orange?logo=openjdk](https://img.shields.io/badge/Java-21-orange?logo=openjdk)" alt="Java 21"/>   \<img src="[https://img.shields.io/badge/Spring%20Boot-3.5-green?logo=springboot](https://img.shields.io/badge/Spring%20Boot-3.5-green?logo=springboot)" alt="Spring Boot"/>   \<img src="[https://img.shields.io/badge/React-19-blue?logo=react](https://img.shields.io/badge/React-19-blue?logo=react)" alt="React"/>   \<img src="[https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql)" alt="PostgreSQL"/>   \<img src="[https://img.shields.io/badge/Authentication-JWT-black?logo=jsonwebtokens](https://img.shields.io/badge/Authentication-JWT-black?logo=jsonwebtokens)" alt="JWT"/>   \<img src="[https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)" alt="Maven"/> \</p>

\<p align="center">   \<a href="#-overview">Overview\</a> •   \<a href="#-key-features">Features\</a> •   \<a href="#-technology-stack">Tech Stack\</a> •   \<a href="#-architecture">Architecture\</a> •   \<a href="#-getting-started">Getting Started\</a> \</p>

---

## 📌 Overview

**ClearPath** is an intelligent academic analytics and backlog recovery platform designed to help students understand, monitor, and improve their academic performance.

Traditional academic systems primarily store student records. ClearPath goes a step further by analyzing academic information and transforming it into meaningful insights, risk assessments, and structured recovery recommendations.

The platform helps students identify academic weaknesses, monitor backlogs, understand their academic risk level, and plan their preparation more effectively.

### 🎯 The Problem

Students dealing with multiple backlogs or inconsistent academic performance often struggle with:

- Understanding their overall academic standing.
- Identifying subjects that require immediate attention.
- Tracking academic progress and examination attempts.
- Prioritizing backlogs effectively.
- Creating a structured academic recovery strategy.

### 💡 The Solution

ClearPath provides a centralized platform that combines academic data management with rule-based analytics and recovery planning.

Instead of simply displaying academic records, it helps transform those records into actionable academic insights.

---

## ✨ Key Features

### 📊 1. Academic Dashboard

- Centralized view of academic performance.
- Overview of backlogs and academic progress.
- Quick access to important academic information.
- Performance indicators and academic summaries.

### 📚 2. Backlog Management

- Maintain and track academic backlogs.
- Monitor backlog-related information.
- Identify subjects requiring attention.
- Support structured backlog recovery.

### 🧠 3. Academic Risk Assessment

- Rule-based academic risk evaluation.
- Academic risk classification.
- Identification of factors contributing to academic risk.
- Helps students understand areas requiring improvement.

### 📈 4. Academic Analytics

- Analyze academic performance.
- Evaluate academic progress.
- Identify weak subjects.
- Generate meaningful academic insights.

### 🎯 5. Pass Probability Estimation

- Estimate examination pass probability using academic indicators.
- Consider academic performance and active backlogs.
- Provide an additional perspective on academic readiness.

### 🗺️ 6. Backlog Recovery Roadmap

- Generate structured academic recovery recommendations.
- Support backlog prioritization.
- Help students organize their recovery efforts.

### 📝 7. Examination Attempt Tracking

- Maintain examination attempt records.
- Track subject-wise examination information.
- Support academic progress monitoring.

### 🔔 8. Notification System

- Academic alerts and notifications.
- Backlog-related notifications.
- Weak-subject alerts.
- Examination attempt notifications.
- Recovery roadmap notifications.

### 🔐 9. Secure Authentication

- User registration and login.
- JWT-based authentication.
- Spring Security integration.
- Password encryption using BCrypt.

---

## 🛠️ Technology Stack

| Layer                | Technologies                        |
| -------------------- | ----------------------------------- |
| Frontend             | React, JavaScript, HTML, CSS        |
| Build Tool           | Vite                                |
| Backend              | Java, Spring Boot                   |
| Backend Architecture | Spring MVC, REST APIs               |
| Security             | Spring Security, JWT, BCrypt        |
| Persistence          | Spring Data JPA, Hibernate          |
| Database             | PostgreSQL                          |
| Build Management     | Maven                               |
| API Testing          | Postman, Swagger / OpenAPI          |
| Development Tools    | IntelliJ IDEA, VS Code, Git, GitHub |

---

## 🏗️ Architecture

ClearPath follows a layered backend architecture with a separate React frontend.

```text
                 ┌─────────────────────────┐
                 │       React UI          │
                 │     Frontend Layer      │
                 └────────────┬────────────┘
                              │
                         REST APIs
                              │
                 ┌────────────▼────────────┐
                 │     Spring Boot         │
                 │    Controller Layer     │
                 └────────────┬────────────┘
                              │
                 ┌────────────▼────────────┐
                 │     Service Layer       │
                 │ Business Logic &        │
                 │ Academic Analytics      │
                 └────────────┬────────────┘
                              │
                 ┌────────────▼────────────┐
                 │    Repository Layer     │
                 │    Spring Data JPA      │
                 └────────────┬────────────┘
                              │
                 ┌────────────▼────────────┐
                 │     PostgreSQL          │
                 │      Database           │
                 └─────────────────────────┘
```

### Backend Design

The backend is organized into separate layers:

- **Controller:** Handles incoming HTTP requests and API responses.
- **Service:** Contains business logic, academic calculations, and analytics.
- **Repository:** Handles database operations using Spring Data JPA.
- **Entity:** Represents database entities.
- **DTO:** Transfers structured data between application layers.
- **Security:** Handles authentication and authorization.

---

## 📂 Project Structure

```text
ClearPath/
│
├── clearpath-frontend/
│   ├── public/
│   ├── src/
│   │   ├── api/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── clearpath_backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/clearpath/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
└── .gitignore
```

---

## ⚙️ Getting Started

Follow these instructions to run ClearPath locally.

### Prerequisites

Make sure you have installed:

- Java 21 or compatible JDK
- Node.js and npm
- PostgreSQL
- Git
- IntelliJ IDEA or VS Code

### 1. Clone the Repository

```bash
git clone https://github.com/Shiva-Na/ClearPath.git
cd ClearPath
```

### 2. Backend Setup

Navigate to the backend directory:

```bash
cd clearpath_backend
```

Configure your PostgreSQL database connection and JWT secret in your local Spring Boot configuration.

Do not commit database passwords, JWT secrets, or other credentials to GitHub.

Run the backend:

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open another terminal and navigate to the frontend directory:

```bash
cd clearpath-frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend runs on the Vite development URL, typically:

```text
http://localhost:5173
```

Make sure the frontend API configuration points to the running backend.

---

## 🔒 Security Considerations

- JWT-based authentication.
- Password hashing using BCrypt.
- Spring Security integration.
- Protected backend resources.
- Database credentials and JWT secrets should be configured locally or through deployment environment variables.
- Sensitive configuration files should never be committed to the repository.

---

## 🚀 Future Enhancements

Potential areas for further development include:

- Integration with institutional academic systems.
- Automated academic data synchronization.
- More advanced predictive analytics.
- Personalized study recommendations.
- Enhanced academic performance visualizations.
- Production deployment and scalability improvements.

---

## 🎓 Project Objective

ClearPath aims to move beyond traditional student record management by combining academic monitoring, rule-based analytics, and structured backlog recovery planning into one platform.

**The goal is simple: help students understand where they stand academically and identify a clearer path toward improvement.**

---

## 👩‍💻 Developer

**Developed by:** Shiva-Na

**GitHub:** [Shiva-Na](https://github.com/Shiva-Na)

**Project Repository:** [ClearPath](https://github.com/Shiva-Na/ClearPath)

---

\<p align="center">   ⭐ If you find this project interesting, consider giving the repository a star! \</p>

\<p align="center">   \<strong>ClearPath — Analyze. Improve. Recover. Succeed.\</strong> \</p>
