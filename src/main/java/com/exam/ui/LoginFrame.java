package com.exam.ui;

import com.exam.dao.UserDAO;
import com.exam.models.User;
import com.exam.session.SessionManager;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        setTitle("Online Examination System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel titleLabel = new JLabel("System Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(titleLabel);

        JPanel userPanel = new JPanel(new BorderLayout(5, 5));
        userPanel.add(new JLabel("Username:"), BorderLayout.WEST);
        usernameField = new JTextField();
        userPanel.add(usernameField, BorderLayout.CENTER);
        panel.add(userPanel);

        JPanel passPanel = new JPanel(new BorderLayout(5, 5));
        passPanel.add(new JLabel("Password:"), BorderLayout.WEST);
        passwordField = new JPasswordField();
        passPanel.add(passwordField, BorderLayout.CENTER);
        panel.add(passPanel);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> attemptLogin());
        panel.add(loginButton);

        add(panel);
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userDAO.authenticateUser(username, password);
        if (user != null) {
            SessionManager.setCurrentUser(user);
            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user.getFullName());
            this.dispose();
            
            if ("ADMIN".equals(user.getRole())) {
                new AdminDashboard().setVisible(true);
            } else {
                new StudentDashboard().setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
