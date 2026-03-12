package com.exam.dao;

import com.exam.models.Question;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {
    private Connection connection;

    public QuestionDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public boolean addQuestion(Question question) {
        String query = "INSERT INTO Questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, question.getExamId());
            pstmt.setString(2, question.getQuestionText());
            pstmt.setString(3, question.getOptionA());
            pstmt.setString(4, question.getOptionB());
            pstmt.setString(5, question.getOptionC());
            pstmt.setString(6, question.getOptionD());
            pstmt.setString(7, question.getCorrectOption());
            pstmt.setString(8, question.getDifficultyLevel());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding question: " + e.getMessage());
            return false;
        }
    }

    public List<Question> getQuestionsForExam(int examId) {
        List<Question> questions = new ArrayList<>();
        String query = "SELECT * FROM Questions WHERE exam_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                questions.add(new Question(
                    rs.getInt("question_id"),
                    rs.getInt("exam_id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_option"),
                    rs.getString("difficulty_level")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error loading questions: " + e.getMessage());
        }
        return questions;
    }
}
