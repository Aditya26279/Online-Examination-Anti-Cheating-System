package com.exam.ui;

import com.exam.dao.ExamDAO;
import com.exam.dao.QuestionDAO;
import com.exam.models.Exam;
import com.exam.models.Question;
import com.exam.session.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private ExamDAO examDAO;
    private QuestionDAO questionDAO;
    private JList<String> examJList;
    private DefaultListModel<String> listModel;
    private List<Exam> exams;

    public StudentDashboard() {
        examDAO = new ExamDAO();
        questionDAO = new QuestionDAO();
        
        setTitle("Student Dashboard - " + SessionManager.getCurrentUser().getFullName());
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Available Examinations");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        examJList = new JList<>(listModel);
        examJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(examJList);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        loadExams();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton startBtn = new JButton("Start Exam");
        startBtn.addActionListener(e -> startSelectedExam());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        buttonPanel.add(startBtn);
        buttonPanel.add(logoutBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
    }

    private void loadExams() {
        exams = examDAO.getAllExams();
        for (Exam exam : exams) {
            listModel.addElement(exam.getTitle() + " (" + exam.getDurationMinutes() + " mins)");
        }
    }

    private void startSelectedExam() {
        int index = examJList.getSelectedIndex();
        if (index >= 0) {
            Exam selectedExam = exams.get(index);
            List<Question> questions = questionDAO.getQuestionsForExam(selectedExam.getExamId());
            
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "This exam has no questions yet.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to start '" + selectedExam.getTitle() + "'?\nThe timer will begin immediately.", 
                "Start Exam", JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new ExamEngineFrame(selectedExam, questions).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an exam to start.");
        }
    }
}
