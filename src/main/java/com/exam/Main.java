package com.exam;

import com.exam.dao.DatabaseConnection;
import com.exam.dao.UserDAO;
import com.exam.models.User;
import com.exam.ui.LoginFrame;

import javax.swing.SwingUtilities;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("Initializing Examination System Phase 3...");
        
        // Initialize Database
        Connection conn = DatabaseConnection.getConnection();
        
        if (conn != null) {
            // Ensure a default admin exists
            UserDAO userDAO = new UserDAO();
            if (userDAO.authenticateUser("admin", "admin123") == null) {
                userDAO.registerUser(new User(0, "admin", "admin123", "ADMIN", "System Administrator"));
            }
            if (userDAO.authenticateUser("student", "student123") == null) {
                userDAO.registerUser(new User(0, "student", "student123", "STUDENT", "Demo Student"));
            }
            
            // Launch GUI
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        } else {
            System.err.println("Fatal Error: Could not connect to the local SQLite database.");
        }
    }
}
