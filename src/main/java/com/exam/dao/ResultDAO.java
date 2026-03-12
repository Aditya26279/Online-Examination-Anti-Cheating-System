package com.exam.dao;

import com.exam.models.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultDAO {
    private Connection connection;

    public ResultDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public int saveResultAndGetId(Result result) {
        String query = "INSERT INTO Results (user_id, exam_id, score, cheating_score, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, result.getUserId());
            pstmt.setInt(2, result.getExamId());
            pstmt.setInt(3, result.getScore());
            pstmt.setInt(4, result.getCheatingScore());
            pstmt.setString(5, result.getStatus());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving result: " + e.getMessage());
        }
        return -1;
    }

    public List<Result> getResultsForUser(int userId) {
        List<Result> results = new ArrayList<>();
        String query = "SELECT * FROM Results WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                results.add(new Result(
                    rs.getInt("result_id"),
                    rs.getInt("user_id"),
                    rs.getInt("exam_id"),
                    rs.getInt("score"),
                    rs.getInt("cheating_score"),
                    rs.getString("status"),
                    rs.getTimestamp("completed_at")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error loading results: " + e.getMessage());
        }
        return results;
    }
}
