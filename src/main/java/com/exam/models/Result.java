package com.exam.models;

import java.sql.Timestamp;

public class Result {
    private int resultId;
    private int userId;
    private int examId;
    private int score;
    private int cheatingScore;
    private String status;
    private Timestamp completedAt;

    public Result(int resultId, int userId, int examId, int score, int cheatingScore, String status, Timestamp completedAt) {
        this.resultId = resultId;
        this.userId = userId;
        this.examId = examId;
        this.score = score;
        this.cheatingScore = cheatingScore;
        this.status = status;
        this.completedAt = completedAt;
    }

    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getCheatingScore() { return cheatingScore; }
    public void setCheatingScore(int cheatingScore) { this.cheatingScore = cheatingScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
}
