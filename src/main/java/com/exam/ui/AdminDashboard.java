package com.exam.ui;

import com.exam.dao.ExamDAO;
import com.exam.dao.QuestionDAO;
import com.exam.models.Exam;
import com.exam.models.Question;
import com.exam.session.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private ExamDAO examDAO;
    private QuestionDAO questionDAO;
    private JComboBox<String> examComboBox;
    private List<Exam> exams;

    public AdminDashboard() {
        examDAO = new ExamDAO();
        questionDAO = new QuestionDAO();
        
        setTitle("Admin Dashboard - Question Bank Management");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();

        // Exam Creation Tab
        JPanel examPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        examPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField titleField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField totalMarksField = new JTextField();
        JTextField passingMarksField = new JTextField();
        
        examPanel.add(new JLabel("Exam Title:")); examPanel.add(titleField);
        examPanel.add(new JLabel("Duration (mins):")); examPanel.add(durationField);
        examPanel.add(new JLabel("Total Marks:")); examPanel.add(totalMarksField);
        examPanel.add(new JLabel("Passing Marks:")); examPanel.add(passingMarksField);
        
        JButton createExamBtn = new JButton("Create Exam");
        createExamBtn.addActionListener(e -> {
            try {
                Exam exam = new Exam(0, titleField.getText(), 
                    Integer.parseInt(durationField.getText()), 
                    Integer.parseInt(totalMarksField.getText()), 
                    Integer.parseInt(passingMarksField.getText()), 
                    SessionManager.getCurrentUser().getUserId());
                if (examDAO.createExam(exam)) {
                    JOptionPane.showMessageDialog(this, "Exam Created Successfully!");
                    refreshExamList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create exam.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter numbers for duration/marks.");
            }
        });
        examPanel.add(new JLabel("")); // spacer
        examPanel.add(createExamBtn);
        
        // Question Bank Tab
        JPanel questionPanel = new JPanel(new BorderLayout(10, 10));
        questionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel qTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        examComboBox = new JComboBox<>();
        refreshExamList();
        qTopPanel.add(new JLabel("Select Exam: "));
        qTopPanel.add(examComboBox);
        questionPanel.add(qTopPanel, BorderLayout.NORTH);
        
        JPanel qFormPanel = new JPanel(new GridLayout(7, 2, 5, 5));
        JTextArea qTextArea = new JTextArea(3, 20);
        JTextField optA = new JTextField();
        JTextField optB = new JTextField();
        JTextField optC = new JTextField();
        JTextField optD = new JTextField();
        JComboBox<String> correctOpt = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        
        qFormPanel.add(new JLabel("Question:")); qFormPanel.add(new JScrollPane(qTextArea));
        qFormPanel.add(new JLabel("Option A:")); qFormPanel.add(optA);
        qFormPanel.add(new JLabel("Option B:")); qFormPanel.add(optB);
        qFormPanel.add(new JLabel("Option C:")); qFormPanel.add(optC);
        qFormPanel.add(new JLabel("Option D:")); qFormPanel.add(optD);
        qFormPanel.add(new JLabel("Correct Option:")); qFormPanel.add(correctOpt);
        
        JButton addQBtn = new JButton("Add Question to Bank");
        addQBtn.addActionListener(e -> {
            int selectedIdx = examComboBox.getSelectedIndex();
            if (selectedIdx < 0 || exams.isEmpty()) return;
            Exam selectedExam = exams.get(selectedIdx);
            
            Question q = new Question(0, selectedExam.getExamId(), qTextArea.getText(), 
                optA.getText(), optB.getText(), optC.getText(), optD.getText(), 
                correctOpt.getSelectedItem().toString(), "MEDIUM");
            
            if (questionDAO.addQuestion(q)) {
                JOptionPane.showMessageDialog(this, "Question added!");
                qTextArea.setText(""); optA.setText(""); optB.setText(""); optC.setText(""); optD.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add question.");
            }
        });
        qFormPanel.add(new JLabel(""));
        qFormPanel.add(addQBtn);
        
        questionPanel.add(qFormPanel, BorderLayout.CENTER);

        tabbedPane.addTab("Create Exam", examPanel);
        tabbedPane.addTab("Manage Question Bank", questionPanel);

        // Logout Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        bottomPanel.add(logoutBtn);

        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void refreshExamList() {
        examComboBox.removeAllItems();
        exams = examDAO.getAllExams();
        for (Exam e : exams) {
            examComboBox.addItem(e.getTitle() + " (ID: " + e.getExamId() + ")");
        }
    }
}
