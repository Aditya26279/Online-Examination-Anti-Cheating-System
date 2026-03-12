package com.exam.dao;

import com.exam.models.ActivityLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ActivityLogDAO {
    private Connection connection;

    public ActivityLogDAO() {
        connection = DatabaseConnection.getConnection();
    }

    public boolean saveLog(ActivityLog log) {
        String query = "INSERT INTO ActivityLogs (result_id, event_timestamp, event_type, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, log.getResultId());
            pstmt.setTimestamp(2, log.getEventTimestamp());
            pstmt.setString(3, log.getEventType());
            pstmt.setString(4, log.getDescription());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving activity log: " + e.getMessage());
            return false;
        }
    }
}
