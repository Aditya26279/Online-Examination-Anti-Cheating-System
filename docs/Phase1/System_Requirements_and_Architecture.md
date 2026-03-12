# System Requirements and Architecture

This document outlines the System Requirements and Architecture for the Online Examination & Anti-Cheating System from a **Software Engineering & Project Management** perspective.

## 1. Project Scope
The project aims to build a robust desktop-based examination system that enables administrators to manage question banks and exams, and students to take exams securely. A core component of this system is the anti-cheating module that relies on heuristic algorithms and system listeners to detect unauthorized behavior during the exam.

## 2. Requirements Gathering

### 2.1 Functional Requirements
- **User Authentication**: Secure login for Admin and Student roles.
- **Admin Dashboard**: Create, update, and delete examinations. Add and manage multiple-choice questions (MCQs) for each exam.
- **Student Dashboard**: View available exams, upcoming exams, and past results.
- **Exam Engine**: Display questions natively, enforce time limits, and automatically submit when the timer expires.
- **Anti-Cheating Tracking**: 
  - System must detect if the exam window loses focus (e.g., student switches to a browser).
  - System must detect if the application is minimized.
  - System must automatically terminate and score the exam if a specific cheating threshold is reached.
- **Result Generation**: Calculate scores immediately upon submission and display pass/fail status.

### 2.2 Non-Functional Requirements
- **Performance**: The transitions between questions must load in under 1 second (O(1) continuous access after initial load).
- **Security**: Passwords must be hashed. Exam questions should not be easily extractable from local memory.
- **Reliability**: The system must not crash if the database connection temporarily drops. It should recover gracefully.
- **Usability**: Clean and intuitive UI built with Java Swing.

## 3. System Architecture

The project follows a standard **Three-Tier Architecture** implemented within a thick-client model:

### 3.1 Presentation Layer (GUI)
- Implemented using **Core Java (Swing/AWT)**.
- Follows the Observer pattern for event handling (e.g., button clicks, window focus events).

### 3.2 Business Logic Layer
- Contains the core logic components:
  - `ExamController`: Manages state and flow of the test.
  - `CheatingDetector`: Runs in a separate Thread, analyzing incoming events and calculating the probability of cheating based on ADA heuristics.
  - `QuestionRandomizer`: Ensures each student receives questions in a unique sequence using the Fisher-Yates array shuffling algorithm.

### 3.3 Data Access Layer & DBMS
- Implemented using **JDBC** (Java Database Connectivity).
- Uses **DAO (Data Access Object)** design pattern to separate SQL queries from Java business logic.
- Relies on **SQLite** for lightweight, self-contained relational database management.

## 4. Software Development Life Cycle (SDLC)
The project will be developed using an **Iterative Waterfall Model**:
1. **Phase 1**: Planning, Requirements, and Architectural Design.
2. **Phase 2**: Database Design and Java DAO Implementation.
3. **Phase 3**: GUI and Exam Engine Logic Implementation.
4. **Phase 4**: Anti-Cheating Algorithm Implementation and Integration.
5. **Phase 5**: Acceptance Testing and Final Delivery.

## 5. UML Mappings (Conceptual)

- **Use Case Diagram**:
  - `Admin` participates in -> (Manage Questions), (Manage Exams), (View All Results).
  - `Student` participates in -> (Take Exam), (View Personal Result).
  - `System Module` participates in -> (Monitor Activity), (Auto-Submit).

- **Class Diagram** (Core Classes):
  - `AppManager` (Singleton)
  - `User`, `Admin extends User`, `Student extends User`
  - `ExamSession` aggregates `Question` and `ActivityLog`
