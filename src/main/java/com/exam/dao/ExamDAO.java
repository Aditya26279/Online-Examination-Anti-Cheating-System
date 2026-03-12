package com.exam.dao;

import com.exam.models.Exam;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {
    private Connection connection;

    public ExamDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public boolean createExam(Exam exam) {
        String query = "INSERT INTO Exams (title, duration_minutes, total_marks, passing_marks, created_by) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, exam.getTitle());
            pstmt.setInt(2, exam.getDurationMinutes());
            pstmt.setInt(3, exam.getTotalMarks());
            pstmt.setInt(4, exam.getPassingMarks());
            pstmt.setInt(5, exam.getCreatedBy());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating exam: " + e.getMessage());
            return false;
        }
    }

    public List<Exam> getAllExams() {
        List<Exam> exams = new ArrayList<>();
        String query = "SELECT * FROM Exams";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                exams.add(new Exam(
                    rs.getInt("exam_id"),
                    rs.getString("title"),
                    rs.getInt("duration_minutes"),
                    rs.getInt("total_marks"),
                    rs.getInt("passing_marks"),
                    rs.getInt("created_by")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting exams: " + e.getMessage());
        }
        return exams;
    }
}
