# Online Examination & Anti-Cheating System

This project is a comprehensive localized examination system engineered specifically to incorporate critical facets of **Database Management Systems**, **Software Engineering**, **Design of Algorithms**, and **Core Java Programming**.

## Technical Architecture

* **UI Engine Layer**: Built natively in Java Swing with custom multi-threaded `javax.swing.Timer` timers to isolate the examination ticker from the primary Event Dispatch Thread (EDT).
* **DBMS Layer**: Designed optimally in 3rd Normal Form. Relies on the pure `java.sql.*` API encapsulating raw PreparedStatements targeting local self-contained `SQLite` databases by using strict Data Access Objects (DAOs).
* **ADA (Algorithms) Layer**: Extensively utilizes deterministic algorithms. Employs the `O(N)` **Fisher-Yates** randomization shuffle sequence algorithm to uniformly scramble MCQ indices, mitigating synchronous cheating. Further incorporates an `O(1)` heuristic scoring system to accumulate and classify anomalous key events dynamically.
* **SE & PM**: Architected systematically using thick-client Three-Tier model patterns, integrating `Maven` automation to orchestrate dependency resolution cleanly.

## Requirements

Ensure the host environment is equipped with:
* Maven `3.x+` (Available globally via Windows PATH)
* Java `JDK 17` or greater to support embedded SQLite connectivity schemas.

## Build and Launch (Windows)

A custom `run.bat` script handles automatic compilation, JAR creation via `maven-shade-plugin`, and UI launching.

1. Double click `run.bat` located in the project's root folder.
2. The Database schema, `exam_system.db`, will silently scaffold securely alongside the binary if not present.

### Default Login Information:
The local JDBC system will automatically mint root credentials inside the SQLite tables upon first-run if they do not exist.

**Standard Evaluation Student:**
* **Username**: `student`
* **Password**: `student123`
