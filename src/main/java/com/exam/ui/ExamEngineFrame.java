package com.exam.ui;

import com.exam.algorithms.CheatingDetector;
import com.exam.algorithms.QuestionRandomizer;
import com.exam.dao.ActivityLogDAO;
import com.exam.dao.ResultDAO;
import com.exam.models.ActivityLog;
import com.exam.models.Exam;
import com.exam.models.Question;
import com.exam.models.Result;
import com.exam.session.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ExamEngineFrame extends JFrame {
    private Exam exam;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private Timer examTimer;
    private int timeLeft; // in seconds

    private JLabel timerLabel;
    private JLabel questionLabel;
    private JRadioButton optA, optB, optC, optD;
    private ButtonGroup optionsGroup;
    private JButton nextButton;
    
    // Store user answers
    private String[] userAnswers;
    
    // Phase 4: Anti-Cheating subsystem
    private CheatingDetector cheatingDetector;
    private KeyEventDispatcher keyEventDispatcher;

    public ExamEngineFrame(Exam exam, List<Question> originalQuestions) {
        this.exam = exam;
        
        // Clone and Shuffle questions using Fisher-Yates (ADA Requirement)
        this.questions = new ArrayList<>(originalQuestions);
        QuestionRandomizer.shuffleQuestions(this.questions);
        
        this.userAnswers = new String[this.questions.size()];
        this.timeLeft = exam.getDurationMinutes() * 60;
        this.cheatingDetector = new CheatingDetector();

        setTitle("Examination: " + exam.getTitle());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Prevent closing accidentally
        setLocationRelativeTo(null);
        setResizable(false);
        setAlwaysOnTop(true); // Force exam to stay on top

        initUI();
        startTimer();
        displayQuestion(0);
        
        setupAntiCheatingMonitors();
    }
    
    // Anti-Cheating Monitor Setups
    private void setupAntiCheatingMonitors() {
        // 1. Window Focus Listener (Detecting clicks outside of exam application)
        this.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                handleCheatingEvent("FOCUS_LOST", null);
            }
        });

        // 2. Window State Listener (Detecting app minimization)
        this.addWindowStateListener(new WindowAdapter() {
            @Override
            public void windowStateChanged(WindowEvent e) {
                if ((e.getNewState() & Frame.ICONIFIED) == Frame.ICONIFIED) {
                    handleCheatingEvent("MINIMIZED", null);
                }
            }
        });
        
        // 3. Global Keystroke Monitor (Detecting Windows Key, Alt-Tab attempts)
        keyEventDispatcher = e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_WINDOWS) {
                    handleCheatingEvent("KEYSTROKE", "Windows Key");
                } else if (keyCode == KeyEvent.VK_ALT) {
                    handleCheatingEvent("KEYSTROKE", "Alt Key");
                }
            }
            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keyEventDispatcher);
    }
    
    private void handleCheatingEvent(String eventType, String detail) {
        boolean isDisqualified = false;
        String warningMsg = "";
        
        if ("FOCUS_LOST".equals(eventType)) {
            isDisqualified = cheatingDetector.registerFocusLost();
            warningMsg = "Warning: Focus Lost! You switched windows. Current Cheating Score: " + cheatingDetector.getScore();
        } else if ("MINIMIZED".equals(eventType)) {
            isDisqualified = cheatingDetector.registerWindowMinimized();
            warningMsg = "Warning: Window Minimized! Current Cheating Score: " + cheatingDetector.getScore();
        } else if ("KEYSTROKE".equals(eventType)) {
            isDisqualified = cheatingDetector.registerSuspiciousKeystroke(detail);
            warningMsg = "Warning: Suspicious key pressed (" + detail + "). Current Cheating Score: " + cheatingDetector.getScore();
        }
        
        if (isDisqualified) {
            JOptionPane.showMessageDialog(this, 
                "CHEATING LIMIT EXCEEDED. Your exam is terminated and you are disqualified.", 
                "Disqualified", JOptionPane.ERROR_MESSAGE);
            submitExam(true);
        } else {
            // Display warnings to user
            JOptionPane.showMessageDialog(this, warningMsg, "Anti-Cheating Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Panel: Timer and Title
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel examTitle = new JLabel("Exam ID: " + exam.getExamId() + " - " + exam.getTitle(), SwingConstants.LEFT);
        examTitle.setFont(new Font("Arial", Font.BOLD, 18));
        
        timerLabel = new JLabel("Time Remaining: --:--", SwingConstants.RIGHT);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setForeground(Color.RED);
        
        topPanel.add(examTitle, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);

        // Center Panel: Question and Options
        JPanel centerPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        questionLabel = new JLabel("Loading question...");
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        
        optA = new JRadioButton("Option A");
        optB = new JRadioButton("Option B");
        optC = new JRadioButton("Option C");
        optD = new JRadioButton("Option D");

        Font font = new Font("Arial", Font.PLAIN, 16);
        optA.setFont(font); optB.setFont(font); optC.setFont(font); optD.setFont(font);

        optionsGroup = new ButtonGroup();
        optionsGroup.add(optA); optionsGroup.add(optB); optionsGroup.add(optC); optionsGroup.add(optD);

        centerPanel.add(questionLabel);
        centerPanel.add(optA);
        centerPanel.add(optB);
        centerPanel.add(optC);
        centerPanel.add(optD);

        // Bottom Panel: Navigation
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nextButton = new JButton("Next Question");
        nextButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        nextButton.addActionListener(e -> {
            saveCurrentAnswer();
            if (currentQuestionIndex < questions.size() - 1) {
                currentQuestionIndex++;
                displayQuestion(currentQuestionIndex);
            } else {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to submit?", "Confirm", JOptionPane.YES_NO_OPTION);
                if(confirm == JOptionPane.YES_OPTION) {
                    submitExam(false);
                }
            }
        });
        
        bottomPanel.add(nextButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void displayQuestion(int index) {
        Question q = questions.get(index);
        questionLabel.setText("<html>Q" + (index + 1) + ": " + q.getQuestionText() + "</html>");
        optA.setText("A: " + q.getOptionA());
        optB.setText("B: " + q.getOptionB());
        optC.setText("C: " + q.getOptionC());
        optD.setText("D: " + q.getOptionD());
        
        // Clear selection or load previous answer
        optionsGroup.clearSelection();
        if (userAnswers[index] != null) {
            switch (userAnswers[index]) {
                case "A": optA.setSelected(true); break;
                case "B": optB.setSelected(true); break;
                case "C": optC.setSelected(true); break;
                case "D": optD.setSelected(true); break;
            }
        }
        
        if (index == questions.size() - 1) {
            nextButton.setText("Finish & Submit Exam");
        } else {
            nextButton.setText("Next Question");
        }
    }

    private void saveCurrentAnswer() {
        if (optA.isSelected()) userAnswers[currentQuestionIndex] = "A";
        else if (optB.isSelected()) userAnswers[currentQuestionIndex] = "B";
        else if (optC.isSelected()) userAnswers[currentQuestionIndex] = "C";
        else if (optD.isSelected()) userAnswers[currentQuestionIndex] = "D";
    }

    private void startTimer() {
        examTimer = new Timer(1000, e -> {
            if (timeLeft > 0) {
                timeLeft--;
                int minutes = timeLeft / 60;
                int seconds = timeLeft % 60;
                timerLabel.setText(String.format("Time Remaining: %02d:%02d", minutes, seconds));
            } else {
                examTimer.stop();
                JOptionPane.showMessageDialog(this, "Time is up! Submitting exam automatically.", "Time Out", JOptionPane.WARNING_MESSAGE);
                saveCurrentAnswer();
                submitExam(false);
            }
        });
        examTimer.start();
    }

    private void submitExam(boolean isDisqualified) {
        if (examTimer != null && examTimer.isRunning()) {
            examTimer.stop();
        }
        
        // Remove Keystroke listener
        if (keyEventDispatcher != null) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(keyEventDispatcher);
        }

        // Calculate Score
        score = 0;
        int maxMarks = exam.getTotalMarks();
        int marksPerQuestion = (questions.size() > 0) ? (maxMarks / questions.size()) : 0; 

        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getCorrectOption().equals(userAnswers[i])) {
                score += marksPerQuestion;
            }
        }

        String passStatus = isDisqualified ? "DISQUALIFIED" : (score >= exam.getPassingMarks() ? "PASS" : "FAIL");
        
        // If disqualified, zero out the score or keep it depending on policy. Let's keep it but mark status DISQUALIFIED.

        // Save Result
        Result result = new Result(0, SessionManager.getCurrentUser().getUserId(), exam.getExamId(), score, cheatingDetector.getScore(), passStatus, new Timestamp(System.currentTimeMillis()));
        ResultDAO resultDAO = new ResultDAO();
        int generatedResultId = resultDAO.saveResultAndGetId(result);
        
        if (generatedResultId > 0) {
            // Save all Activity Logs
            ActivityLogDAO logDAO = new ActivityLogDAO();
            for(ActivityLog log : cheatingDetector.getIncidentLogs()) {
                log.setResultId(generatedResultId);
                logDAO.saveLog(log);
            }
            if(!isDisqualified) {
                JOptionPane.showMessageDialog(this, "Exam Submitted Successfully!\nYour Score: " + score + "/" + maxMarks + "\nStatus: " + passStatus);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error saving result to database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        this.dispose();
        new StudentDashboard().setVisible(true);
    }
}
